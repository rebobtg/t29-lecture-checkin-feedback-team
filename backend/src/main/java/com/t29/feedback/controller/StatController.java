package com.t29.feedback.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.t29.common.Result;
import com.t29.feedback.service.StatService;
import com.t29.feedback.vo.LectureStatVO;
import com.t29.feedback.vo.MyLectureStatVO;
import com.t29.feedback.vo.OverviewStatVO;
import com.t29.feedback.vo.TrendPointVO;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/** 统计查询（S1–S4）。 */
@Validated
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatController {

    private final StatService statService;

    /** S1 单场统计 */
    @GetMapping("/lectures/{lectureId}")
    public Result<LectureStatVO> lectureStat(@PathVariable @Min(1) Long lectureId) {
        return Result.ok(statService.lectureStat(lectureId));
    }

    /** S2 平台概览（仅管理员） */
    @GetMapping("/overview")
    public Result<OverviewStatVO> overview() {
        return Result.ok(statService.overview());
    }

    /** S3 日期趋势（仅管理员） */
    @GetMapping("/trend")
    public Result<List<TrendPointVO>> trend(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false, defaultValue = "day") String granularity) {
        return Result.ok(statService.trend(startDate, endDate, granularity));
    }

    /** S4 本人讲座统计列表（仅主办方） */
    @GetMapping("/my-lectures")
    public Result<Page<MyLectureStatVO>> myLectures(
            @RequestParam(defaultValue = "1") @Min(1) Integer pageNum,
            @RequestParam(defaultValue = "10") @Min(1) @Max(100) Integer pageSize,
            @RequestParam(required = false) String status) {
        return Result.ok(statService.myLectures(pageNum, pageSize, status));
    }
}
