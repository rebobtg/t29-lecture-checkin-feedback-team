package com.t29.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDateTime;

public class Requests {
  public static final String LECTURE_STATUSES =
      "DRAFT|REG_OPEN|CHECKIN_OPEN|IN_PROGRESS|FEEDBACK_OPEN|CLOSED|CANCELLED";
  public static final String CATEGORIES = "科技前沿|人文艺术|职业成长|学术研究";

  public record Register(
      @Pattern(regexp = "[a-zA-Z0-9_]{4,24}") @NotBlank String username,
      @NotBlank @Size(min = 8, max = 64) String password,
      @NotBlank @Size(max = 40) String displayName) {}

  public record Login(
      @NotBlank @Size(max = 24) String username, @NotBlank @Size(max = 64) String password) {}

  public record Password(
      @NotBlank @Size(max = 64) String oldPassword,
      @NotBlank @Size(min = 8, max = 64) String newPassword) {}

  public record UserUpdate(
      @NotNull @Pattern(regexp = "STUDENT|ORGANIZER|ADMIN") String role,
      @NotNull @Min(0) @Max(1) Integer enabled) {}

  public record VenueInput(
      @NotBlank @Size(max = 80) String name,
      @NotBlank @Size(max = 120) String location,
      @NotNull @Min(1) @Max(3000) Integer capacity,
      @NotNull @Min(0) @Max(1) Integer enabled) {}

  public record LectureInput(
      @NotBlank @Size(max = 100) String title,
      @NotBlank @Size(max = 2000) String summary,
      @NotBlank @Size(max = 60) String speaker,
      @NotBlank @Pattern(regexp = CATEGORIES) String category,
      @NotNull @Positive Long venueId,
      @NotNull @Min(1) @Max(3000) Integer capacity,
      @NotNull LocalDateTime registrationDeadline,
      @NotNull LocalDateTime checkinOpenAt,
      @NotNull LocalDateTime startAt,
      @NotNull LocalDateTime endAt,
      @NotNull LocalDateTime feedbackDeadline,
      @Min(0) Integer version,
      @Pattern(regexp = "auto|technology|architecture|notebook|library|lecture-hall")
          String coverKey) {}

  public record Transition(
      @NotBlank @Pattern(regexp = "PUBLISH|OPEN_CHECKIN|START|FINISH|CLOSE|CANCEL") String action,
      @NotNull @Min(0) Integer version,
      @NotBlank @Size(max = 300) String remark) {}
}
