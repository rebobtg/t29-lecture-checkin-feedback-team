package com.t29.vo;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class LectureVO {
  private Long id;
  private String title,
      summary,
      speaker,
      category,
      coverKey,
      status,
      venueName,
      venueLocation,
      organizerName;
  private Long organizerId, venueId;
  private Integer capacity, version;
  private LocalDateTime registrationDeadline,
      checkinOpenAt,
      startAt,
      endAt,
      feedbackDeadline,
      createdAt;
}
