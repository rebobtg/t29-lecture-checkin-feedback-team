package com.t29.controller;

import com.t29.common.Result;
import io.swagger.v3.oas.annotations.Operation;
import java.util.Map;
import org.springframework.web.bind.annotation.*;

@RestController
public class HealthController {
  @io.swagger.v3.oas.annotations.security.SecurityRequirements
  @GetMapping("/api/health")
  @Operation(summary = "进程存活探针")
  public Result<Map<String, String>> health() {
    return Result.ok(Map.of("status", "UP", "service", "t29-backend"));
  }
}
