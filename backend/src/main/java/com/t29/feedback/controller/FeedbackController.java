package com.t29.feedback.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.t29.common.Result;
import com.t29.feedback.dto.FeedbackCreateDTO;
import com.t29.feedback.dto.ReplyCreateDTO;
import com.t29.feedback.service.FeedbackService;
import com.t29.feedback.vo.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/** 反馈评价与主办方回复。权限和事务由服务层处理。 */
@Validated
@Tag(name = "讲座反馈与回复")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class FeedbackController {

  private final FeedbackService feedbackService;

  @Operation(summary = "学生提交讲座反馈")
  @PostMapping("/feedbacks")
  public Result<Map<String, Object>> create(@Valid @RequestBody FeedbackCreateDTO dto) {
    return Result.ok(feedbackService.create(dto));
  }

  @Operation(summary = "分页查看本人的反馈")
  @GetMapping("/feedbacks/my")
  public Result<Page<FeedbackVO>> myFeedbacks(
      @RequestParam(defaultValue = "1") @Min(1) Integer pageNum,
      @RequestParam(defaultValue = "10") @Min(1) @Max(100) Integer pageSize,
      @RequestParam(required = false) @Size(max = 100) String lectureTitle) {
    return Result.ok(feedbackService.myPage(pageNum, pageSize, lectureTitle));
  }

  @Operation(summary = "查询本人待评价的讲座")
  @GetMapping("/feedbacks/pending")
  public Result<List<PendingLectureVO>> pending() {
    return Result.ok(feedbackService.pending());
  }

  @Operation(summary = "查询有权查看的反馈详情")
  @GetMapping("/feedbacks/{id}")
  public Result<FeedbackDetailVO> detail(@PathVariable @Min(1) Long id) {
    return Result.ok(feedbackService.detail(id));
  }

  @Operation(summary = "主办方或管理员回复反馈")
  @PostMapping("/feedbacks/{id}/reply")
  public Result<Map<String, Object>> reply(
      @PathVariable @Min(1) Long id, @Valid @RequestBody ReplyCreateDTO dto) {
    Long replyId = feedbackService.reply(id, dto);
    return Result.ok(Map.of("replyId", replyId));
  }

  @Operation(summary = "列出本人可管理的讲座")
  @GetMapping("/lectures/manageable")
  public Result<List<ManageableLectureVO>> manageableLectures() {
    return Result.ok(feedbackService.manageableLectures());
  }

  @Operation(summary = "按评分和回复状态分页查询讲座反馈")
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
