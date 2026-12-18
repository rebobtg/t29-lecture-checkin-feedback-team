package com.t29.registration;

import com.t29.common.Result;
import com.t29.vo.PageVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.*;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Validated
@Tag(name = "报名、签到与参与记录")
public class ParticipationController {
  private static final String STATUSES = "REGISTERED|CHECKED_IN|ATTENDED|NO_SHOW|CANCELLED";
  private final ParticipationService service;

  @Operation(summary = "学生报名或重新报名")
  @PostMapping("/lectures/{id}/registrations")
  public Result<RegistrationView> register(@PathVariable @Positive long id) {
    return Result.ok(service.register(id));
  }

  @Operation(summary = "学生取消本人报名")
  @PostMapping({"/registrations/my/{id}/cancel", "/registrations/{id}/cancellations"})
  public Result<RegistrationView> cancel(@PathVariable @Positive long id) {
    return Result.ok(service.cancel(id));
  }

  @Operation(summary = "学生按讲座签到")
  @PostMapping("/lectures/{id}/checkins")
  public Result<RegistrationView> checkinForLecture(@PathVariable @Positive long id) {
    return Result.ok(service.checkinForLecture(id));
  }

  @Operation(summary = "学生按本人报名签到")
  @PostMapping("/registrations/{id}/checkins")
  public Result<RegistrationView> checkinForRegistration(@PathVariable @Positive long id) {
    return Result.ok(service.checkinForRegistration(id));
  }

  @Operation(summary = "查询本人的报名分页")
  @GetMapping("/me/registrations")
  public Result<PageVO<RegistrationView>> mine(
      @RequestParam(defaultValue = "1") @Min(1) @Max(Integer.MAX_VALUE) long page,
      @RequestParam(defaultValue = "10") @Min(1) @Max(100) long size,
      @RequestParam(required = false) @Pattern(regexp = STATUSES) String status,
      @RequestParam(required = false) @Positive Long lectureId) {
    return Result.ok(service.mine(page, size, status, lectureId));
  }

  @Operation(summary = "查询个人参与总数与下一场讲座")
  @GetMapping("/me/registrations/overview")
  public Result<ParticipationOverview> overview() {
    return Result.ok(service.overview());
  }

  @Operation(summary = "查询本人报名详情")
  @GetMapping("/registrations/{id}")
  public Result<RegistrationView> detail(@PathVariable @Positive long id) {
    return Result.ok(service.detail(id));
  }

  @Operation(summary = "查询报名处理历史")
  @GetMapping("/registrations/{id}/process-records")
  public Result<List<ParticipationRecord>> history(@PathVariable @Positive long id) {
    return Result.ok(service.history(id));
  }

  @Operation(summary = "主办方查询报名名单")
  @GetMapping("/lectures/{id}/registrations")
  public Result<PageVO<RegistrationView>> registrations(@PathVariable @Positive long id,
      @RequestParam(defaultValue = "1") @Min(1) @Max(Integer.MAX_VALUE) long page,
      @RequestParam(defaultValue = "10") @Min(1) @Max(100) long size,
      @RequestParam(required = false) @Pattern(regexp = STATUSES) String status) {
    return Result.ok(service.roster(id, page, size, status, false));
  }

  @Operation(summary = "主办方查询真实签到名单")
  @GetMapping("/lectures/{id}/checkins")
  public Result<PageVO<RegistrationView>> checkins(@PathVariable @Positive long id,
      @RequestParam(defaultValue = "1") @Min(1) @Max(Integer.MAX_VALUE) long page,
      @RequestParam(defaultValue = "10") @Min(1) @Max(100) long size) {
    return Result.ok(service.roster(id, page, size, null, true));
  }

  @Operation(summary = "主办方查询缺席名单")
  @GetMapping("/lectures/{id}/absences")
  public Result<PageVO<RegistrationView>> absences(@PathVariable @Positive long id,
      @RequestParam(defaultValue = "1") @Min(1) @Max(Integer.MAX_VALUE) long page,
      @RequestParam(defaultValue = "10") @Min(1) @Max(100) long size) {
    return Result.ok(service.roster(id, page, size, "NO_SHOW", false));
  }
}
