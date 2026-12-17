package com.t29.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("venue")
public class Venue {
  @TableId(type = IdType.AUTO)
  private Long id;

  private String name;
  private String location;
  private Integer capacity;
  private Integer enabled;
  private java.time.LocalDateTime createdAt;
}
