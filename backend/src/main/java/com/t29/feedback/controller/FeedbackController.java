package com.t29.feedback.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.t29.common.Result;
import com.t29.feedback.dto.FeedbackCreateDTO;
import com.t29.feedback.dto.ReplyCreateDTO;
import com.t29.feedback.service.FeedbackService;
import com.t29.feedback.vo.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 反馈评价与主办方回复（F1–F6）。
 * Controller 只做参数接收与包装，权限与事务全部在 Service。
 */
@Validated
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService feedbackService;

    /** F1 提交反馈 */
    @PostMapping("/feedbacks")
    public Result<Map<String, Object>> create(@Valid @RequestBody FeedbackCreateDTO dto) {
        return Result.ok(feedbackService.create(dto));
    }

    /** F2 我的反馈 */
    @GetMapping("/feedbacks/my")
    public Result<Page<FeedbackVO>> myFeedbacks(
            @RequestParam(defaultValue = "1") @Min(1) Integer pageNum,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) Integer pageSize,
            @RequestParam(required = false) String lectureTitle) {
        return Result.ok(feedbackService.myPage(pageNum, pageSize, lectureTitle));
    }

    /** F4 待评价讲座。放在 /{id} 之前，语义更清晰（Spring 会优先匹配字面量路径） */
    @GetMapping("/feedbacks/pending")
    public Result<List<PendingLectureVO>> pending() {
        return Result.ok(feedbackService.pending());
    }

    /** F3 反馈详情 */
    @GetMapping("/feedbacks/{id}")
    public Result<FeedbackDetailVO> detail(@PathVariable @Min(1) Long id) {
        return Result.ok(feedbackService.detail(id));
    }

    /** F6 回复反馈 */
    @PostMapping("/feedbacks/{id}/reply")
    public Result<Map<String, Object>> reply(@PathVariable @Min(1) Long id,
                                             @Valid @RequestBody ReplyCreateDTO dto) {
        Long replyId = feedbackService.reply(id, dto);
        return Result.ok(Map.of("replyId", replyId));
    }

    /** 辅助：反馈管理页的讲座下拉（主办方→本人讲座，管理员→全部） */
    @GetMapping("/lectures/manageable")
    public Result<List<ManageableLectureVO>> manageableLectures() {
        return Result.ok(feedbackService.manageableLectures());
    }

    /** F5 主办方反馈分页 */
    @GetMapping("/lectures/{lectureId}/feedbacks")
    public Result<OrganizerFeedbackPageVO> organizerFeedbacks(
            @PathVariable @Min(1) Long lectureId,
            @RequestParam(defaultValue = "1") @Min(1) Integer pageNum,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) Integer pageSize,
            @RequestParam(required = false) @Min(1) @Max(5) Integer rating,
            @RequestParam(required = false) Boolean hasReply) {
        return Result.ok(feedbackService.organizerPage(lectureId, pageNum, pageSize, rating, hasReply));
    }
}
