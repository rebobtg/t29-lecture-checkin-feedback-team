package com.t29.registration;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class RegistrationView {
  private Long id;
  private Long lectureId;
  private Long studentId;
  private String studentName;
  private String lectureTitle;
  private String lectureStatus;
  private String venueName;
  private String status;
  private Integer eligibleAtCutoff;
  private LocalDateTime createdAt;
  private LocalDateTime checkedAt;
  private LocalDateTime registrationDeadline;
  private LocalDateTime checkinOpenAt;
  private LocalDateTime startAt;
  private LocalDateTime feedbackDeadline;
}
