package com.t29.feedback.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.t29.common.Result;
import com.t29.dto.Requests;
import com.t29.feedback.service.StatService;
import com.t29.feedback.vo.LectureStatVO;
import com.t29.feedback.vo.MyLectureStatVO;
import com.t29.feedback.vo.OverviewStatVO;
import com.t29.feedback.vo.TrendPointVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/** 统计查询（S1–S4）。 */
@Validated
@Tag(name = "讲座数据统计")
@RestController
@RequestMapping("/api/statistics")
@RequiredArgsConstructor
public class StatController {

  private final StatService statService;

  @Operation(summary = "查询单场讲座到场率与评分分布")
  @GetMapping("/lectures/{lectureId}")
  public Result<LectureStatVO> lectureStat(@PathVariable @Min(1) Long lectureId) {
    return Result.ok(statService.lectureStat(lectureId));
  }

  @Operation(summary = "管理员查看全平台统计")
  @GetMapping("/overview")
  public Result<OverviewStatVO> overview() {
    return Result.ok(statService.overview());
  }

  @Operation(summary = "管理员按日或周统计讲座、报名和签到")
  @GetMapping("/trend")
  public Result<List<TrendPointVO>> trend(
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
      @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
      @RequestParam(required = false, defaultValue = "day") String granularity) {
    return Result.ok(statService.trend(startDate, endDate, granularity));
  }

  @Operation(summary = "主办方按状态分页查看本人讲座统计")
  @GetMapping("/my-lectures")
  public Result<Page<MyLectureStatVO>> myLectures(
      @RequestParam(defaultValue = "1") @Min(1) Integer pageNum,
      @RequestParam(defaultValue = "10") @Min(1) @Max(100) Integer pageSize,
      @RequestParam(required = false) @Pattern(regexp = Requests.LECTURE_STATUSES) String status) {
    return Result.ok(statService.myLectures(pageNum, pageSize, status));
  }
}
