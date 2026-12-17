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
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Validated
@Tag(name = "管理员用户管理")
public class UserController {
  private final UserService service;

  @GetMapping
  @Operation(summary = "用户多条件分页")
  public Result<PageVO<UserVO>> list(
      @RequestParam(defaultValue = "1") @Min(1) @Max(Integer.MAX_VALUE) long page,
      @RequestParam(defaultValue = "10") @Min(1) @Max(100) long size,
      @RequestParam(required = false) @Size(max = 100) String keyword) {
    return Result.ok(service.list(page, size, keyword));
  }

  @PatchMapping("/{id}")
  @Operation(summary = "更新角色与账号状态")
  public Result<Void> update(
      @PathVariable @Positive long id, @Valid @RequestBody Requests.UserUpdate r) {
    service.update(id, r);
    return Result.ok(null);
  }
}
