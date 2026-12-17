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
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Validated
@Tag(name = "认证与个人信息")
public class AuthController {
  private final AuthService service;

  @io.swagger.v3.oas.annotations.security.SecurityRequirements
  @PostMapping("/register")
  @Operation(summary = "注册学生账号")
  public Result<UserVO> register(@Valid @RequestBody Requests.Register r) {
    return Result.ok(service.register(r));
  }

  @io.swagger.v3.oas.annotations.security.SecurityRequirements
  @PostMapping("/login")
  @Operation(summary = "登录并签发JWT")
  public Result<AuthService.LoginVO> login(@Valid @RequestBody Requests.Login r) {
    return Result.ok(service.login(r));
  }

  @GetMapping("/me")
  @Operation(summary = "获取当前用户")
  public Result<UserVO> me() {
    return Result.ok(UserVO.of(CurrentUser.get()));
  }

  @PutMapping("/password")
  @Operation(summary = "修改密码并撤销旧Token")
  public Result<Void> password(@Valid @RequestBody Requests.Password r) {
    service.password(r);
    return Result.ok(null);
  }
}
