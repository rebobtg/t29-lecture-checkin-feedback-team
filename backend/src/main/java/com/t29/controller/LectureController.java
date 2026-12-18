package com.t29.controller;

import com.t29.common.*;
import com.t29.dto.Requests;
import com.t29.security.*;
import com.t29.service.*;
import com.t29.vo.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/lectures")
@RequiredArgsConstructor
@Validated
@Tag(name = "讲座管理与状态流转")
public class LectureController {
  private final LectureService service;

  @GetMapping
  @Operation(summary = "讲座关联VO条件分页")
  public Result<PageVO<LectureVO>> list(
      @RequestParam(defaultValue = "1") @Min(1) @Max(Integer.MAX_VALUE) long page,
      @RequestParam(defaultValue = "9") @Min(1) @Max(100) long size,
      @RequestParam(required = false) @Size(max = 100) String keyword,
      @RequestParam(required = false)
          @Pattern(regexp = Requests.LECTURE_STATUSES)
          String status,
      @RequestParam(required = false) @Pattern(regexp = Requests.CATEGORIES) String category,
      @RequestParam(required = false)
          @org.springframework.format.annotation.DateTimeFormat(
              iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
          java.time.LocalDate onDate) {
    return Result.ok(service.list(page, size, keyword, status, category, onDate));
  }

  @GetMapping("/overview")
  @Operation(summary = "按讲座阶段聚合概览")
  public Result<java.util.List<java.util.Map<String, Object>>> overview() {
    return Result.ok(service.overview());
  }

  @GetMapping("/{id}")
  @Operation(summary = "查看讲座详情")
  public Result<LectureVO> detail(@PathVariable @Positive long id) {
    return Result.ok(service.detail(id));
  }

  @PostMapping
  @Operation(summary = "创建讲座草稿")
  public Result<LectureVO> create(@Valid @RequestBody Requests.LectureInput r) {
    return Result.ok(service.create(r));
  }

  @PutMapping("/{id}")
  @Operation(summary = "更新讲座草稿")
  public Result<LectureVO> update(
      @PathVariable @Positive long id, @Valid @RequestBody Requests.LectureInput r) {
    return Result.ok(service.update(id, r));
  }

  @PostMapping("/{id}/transitions")
  @Operation(summary = "执行合法的状态迁移")
  public Result<LectureVO> transition(
      @PathVariable @Positive long id, @Valid @RequestBody Requests.Transition r) {
    return Result.ok(service.transition(id, r));
  }

  @GetMapping("/{id}/status-logs")
  @Operation(summary = "查看讲座状态日志")
  public Result<java.util.List<StatusLogVO>> logs(@PathVariable @Positive long id) {
    return Result.ok(service.logs(id));
  }
}
