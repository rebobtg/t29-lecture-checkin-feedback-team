package com.t29.feedback.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.t29.common.BusinessException;
import com.t29.common.OperationLog;
import com.t29.feedback.dto.*;
import com.t29.feedback.entity.*;
import com.t29.feedback.vo.*;
import com.t29.mapper.*;
import com.t29.security.CurrentUser;
import com.t29.service.LectureService;
import java.time.*;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class FeedbackService {
    private final FeedbackMapper feedbacks;
    private final FeedbackReplyMapper replies;
    private final LectureService lectureService;
    private final StatisticsMapper statistics;
    private final Clock clock;

    @Transactional
    public Map<String,Object> create(FeedbackCreateDTO dto) {
        requireStudent();
        // 报名、状态迁移与反馈均先锁定讲座，防止刚关闭反馈时仍能写入。
        var lecture = lectureService.lockVisible(dto.getLectureId());
        var now = LocalDateTime.now(clock).withNano(0);
        if (!"FEEDBACK_OPEN".equals(lecture.getStatus()) || !now.isBefore(lecture.getFeedbackDeadline())) {
            throw new BusinessException(409, "当前不在反馈时段");
        }
        Long registration = feedbacks.eligibleRegistration(lecture.getId(), CurrentUser.id());
        if (registration == null) throw new BusinessException(403, "须先有效签到才可反馈");

        var item = new LectureFeedback();
        item.setRegistrationId(registration);
        item.setScore(dto.getRating().intValueExact());
        item.setContent(dto.getContent().strip());
        item.setCreatedAt(now);
        try {
            feedbacks.insert(item);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(409, "本次参与已提交反馈");
        }
        OperationLog.committed("提交反馈 lectureId={} feedbackId={} actorId={}",
                lecture.getId(), item.getId(), CurrentUser.id());
        return Map.of("feedbackId",item.getId(),"createdAt",now);
    }

    public Page<FeedbackVO> myPage(Integer pageNum,Integer pageSize,String keyword) {
        requireStudent();
        var page = new Page<FeedbackVO>(pageNum,pageSize);
        feedbacks.page(page,CurrentUser.id(),null,keyword == null ? null : keyword.strip(),null,null);
        return page;
    }

    public List<PendingLectureVO> pending() {
        requireStudent();
        return feedbacks.pending(CurrentUser.id(),LocalDateTime.now(clock).withNano(0));
    }

    public FeedbackDetailVO detail(Long id) {
        var item = feedbacks.detail(id);
        if (item == null) throw new BusinessException(404, "反馈不存在");
        if ("STUDENT".equals(CurrentUser.get().getRole())) {
            if (!item.getStudentId().equals(CurrentUser.id())) throw new BusinessException(403, "只可查看本人的反馈");
        } else {
            lectureService.requireOwner(item.getLectureId());
        }
        return item;
    }

    @Transactional
    public Long reply(Long id,ReplyCreateDTO dto) {
        CurrentUser.manager();
        var detail = feedbacks.detail(id);
        if (detail == null) throw new BusinessException(404, "反馈不存在");
        lectureService.requireOwner(detail.getLectureId());
        var reply = new FeedbackReply();
        reply.setFeedbackId(id);
        reply.setActorId(CurrentUser.id());
        reply.setContent(dto.getContent().strip());
        reply.setCreatedAt(LocalDateTime.now(clock).withNano(0));
        try {
            replies.insert(reply);
        } catch (DuplicateKeyException e) {
            throw new BusinessException(409, "该反馈已经回复");
        }
        OperationLog.committed("回复反馈 feedbackId={} replyId={} actorId={}",
                id, reply.getId(), CurrentUser.id());
        return reply.getId();
    }

    public List<ManageableLectureVO> manageableLectures() {
        CurrentUser.manager();
        return feedbacks.manageable(CurrentUser.admin() ? null : CurrentUser.id());
    }

    @Transactional(readOnly = true)
    public OrganizerFeedbackPageVO organizerPage(Long lectureId,Integer pageNum,Integer pageSize,Integer rating,Boolean hasReply) {
        lectureService.requireOwner(lectureId);
        var page = new Page<FeedbackVO>(pageNum,pageSize);
        feedbacks.page(page,null,lectureId,null,rating,hasReply);
        var agg = statistics.aggregate(lectureId);
        var summary = new OrganizerFeedbackPageVO.Summary();
        summary.setTotal(agg.getFeedbackCount());
        summary.setRepliedCount(agg.getRepliedCount());
        summary.setAvgRating(StatMath.average(agg.getRatingSum(),agg.getFeedbackCount()));
        summary.setRatingDistribution(StatMath.distribution(statistics.ratings(lectureId)));
        var result = new OrganizerFeedbackPageVO();
        result.setRecords(page.getRecords());
        result.setTotal(page.getTotal());
        result.setPageNum(page.getCurrent());
        result.setPageSize(page.getSize());
        result.setSummary(summary);
        return result;
    }

    private static void requireStudent() {
        if (!"STUDENT".equals(CurrentUser.get().getRole())) throw new BusinessException(403,"需要学生权限");
    }
}
