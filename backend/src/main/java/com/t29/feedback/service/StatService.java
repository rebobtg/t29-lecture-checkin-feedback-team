package com.t29.feedback.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.t29.common.BusinessException;
import com.t29.feedback.vo.*;
import com.t29.feedback.vo.row.*;
import com.t29.mapper.StatisticsMapper;
import com.t29.security.CurrentUser;
import com.t29.service.LectureService;
import java.time.*;
import java.time.temporal.*;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatService {
    private final StatisticsMapper statistics;
    private final LectureService lectures;

    public LectureStatVO lectureStat(Long id) {
        CurrentUser.manager();
        var lecture = lectures.detail(id);
        var raw = statistics.aggregate(id);
        long base = raw.getRegistrationBase(), checked = raw.getCheckinCount(), feedback = raw.getFeedbackCount();
        var result = new LectureStatVO();
        result.setLectureId(id);
        result.setLectureTitle(lecture.getTitle());
        result.setLectureStatus(lecture.getStatus());
        result.setRegistrationBase(base);
        result.setCheckinCount(checked);
        result.setAbsentCount(raw.getAbsentCount());
        result.setAttendanceRate(StatMath.percent(checked,base));
        result.setFeedbackCount(feedback);
        result.setFeedbackRate(StatMath.percent(feedback,checked));
        result.setAvgRating(StatMath.average(raw.getRatingSum(),feedback));
        result.setRatingDistribution(StatMath.distribution(statistics.ratings(id)));
        result.setHasData(base > 0);
        return result;
    }

    public OverviewStatVO overview() {
        CurrentUser.requireAdmin();
        var raw = statistics.overview();
        var result = new OverviewStatVO();
        result.setLectureTotal(raw.getLectureTotal());
        result.setOngoingLectureCount(raw.getOngoingLectureCount());
        result.setRegistrationTotal(raw.getRegistrationTotal());
        result.setCheckinTotal(raw.getCheckinTotal());
        result.setAttendanceRate(StatMath.percent(raw.getCheckinTotal(),raw.getRegistrationTotal()));
        result.setFeedbackTotal(raw.getFeedbackTotal());
        result.setAvgRating(StatMath.average(raw.getRatingSum(),raw.getFeedbackTotal()));
        result.setHasData(raw.getRegistrationTotal() > 0);
        return result;
    }

    public Page<MyLectureStatVO> myLectures(Integer pageNum,Integer pageSize,String status) {
        if (!"ORGANIZER".equals(CurrentUser.get().getRole())) throw new BusinessException(403, "需要主办方权限");
        var page = new Page<MyLectureStatVO>(pageNum,pageSize);
        statistics.mine(page,CurrentUser.id(),status);
        if (page.getRecords().isEmpty()) return page;
        var ids = page.getRecords().stream().map(MyLectureStatVO::getLectureId).toList();
        var rows = statistics.batch(ids).stream()
                .collect(Collectors.toMap(LectureAggRow::getLectureId, row -> row));
        for (var item : page.getRecords()) {
            var raw = rows.get(item.getLectureId());
            item.setRegistrationBase(raw.getRegistrationBase());
            item.setCheckinCount(raw.getCheckinCount());
            item.setAttendanceRate(StatMath.percent(raw.getCheckinCount(),raw.getRegistrationBase()));
            item.setFeedbackCount(raw.getFeedbackCount());
            item.setAvgRating(StatMath.average(raw.getRatingSum(),raw.getFeedbackCount()));
        }
        return page;
    }

    public List<TrendPointVO> trend(LocalDate start,LocalDate end,String granularity) {
        CurrentUser.requireAdmin();
        long days = ChronoUnit.DAYS.between(start,end);
        if (days < 0 || days >= 90) throw new BusinessException(400, "日期范围应为 1–90 天");
        boolean weekly = "week".equals(granularity);
        if (!weekly && !"day".equals(granularity)) throw new BusinessException(400,"请选择按日或按周统计");
        var byDate = new TreeMap<LocalDate,TrendPointVO>();
        for (var row : statistics.trend(start.atStartOfDay(),end.plusDays(1).atStartOfDay())) {
            LocalDate date = weekly ? row.getStatDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                                    : row.getStatDate();
            var point = byDate.computeIfAbsent(date, day -> {
                var p = new TrendPointVO();
                p.setDate(day.toString());
                p.setLabel(weekly ? day + " 当周" : day.toString());
                return p;
            });
            point.setLectureCount(point.getLectureCount() + row.getLectureCount());
            point.setRegistrationCount(point.getRegistrationCount() + row.getRegistrationCount());
            point.setCheckinCount(point.getCheckinCount() + row.getCheckinCount());
            // 同日或同周的报名、签到可能属于不同讲座，不能相除作为到场率。
        }
        return List.copyOf(byDate.values());
    }
}
