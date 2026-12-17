package com.t29.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("lecture")
public class Lecture {
  @TableId(type = IdType.AUTO)
  private Long id;

  private String title;
  private String summary;
  private String speaker;
  private String category;
  private String coverKey;
  private Long organizerId;
  private Long venueId;
  private Integer capacity;
  private String status;
  private java.time.LocalDateTime registrationDeadline;
  private java.time.LocalDateTime checkinOpenAt;
  private java.time.LocalDateTime startAt;
  private java.time.LocalDateTime endAt;
  private java.time.LocalDateTime feedbackDeadline;
  private Integer version;
  private java.time.LocalDateTime createdAt;
}
