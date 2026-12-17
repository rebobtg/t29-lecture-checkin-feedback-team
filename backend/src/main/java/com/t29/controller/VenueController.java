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
@RequestMapping("/api/venues")
@RequiredArgsConstructor
@Validated
@Tag(name = "场地管理")
public class VenueController {
  private final VenueService service;

  @GetMapping
  @Operation(summary = "获取场地列表")
  public Result<java.util.List<VenueVO>> list() {
    return Result.ok(service.list().stream().map(VenueVO::of).toList());
  }

  @PostMapping
  @Operation(summary = "新增场地")
  public Result<VenueVO> create(@Valid @RequestBody Requests.VenueInput r) {
    return Result.ok(VenueVO.of(service.create(r)));
  }

  @PutMapping("/{id}")
  @Operation(summary = "修改场地")
  public Result<VenueVO> update(
      @PathVariable @Positive long id, @Valid @RequestBody Requests.VenueInput r) {
    return Result.ok(VenueVO.of(service.update(id, r)));
  }
}
