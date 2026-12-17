package com.t29.registration;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("lecture_registration")
public class Registration {
  @TableId(type = IdType.AUTO)
  private Long id;
  private Long lectureId;
  private Long studentId;
  private String status;
  private Integer eligibleAtCutoff;
  private Integer version;
  private LocalDateTime createdAt;
}
