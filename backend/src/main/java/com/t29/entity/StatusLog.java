package com.t29.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("business_status_log")
public class StatusLog {
  @TableId(type = IdType.AUTO)
  private Long id;

  private Long lectureId;
  private Long registrationId;
  private String businessType;
  private String fromStatus;
  private String toStatus;
  private Long actorId;
  private String remark;
  private java.time.LocalDateTime createdAt;
}
