package com.t29.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

@Data
@TableName("sys_user")
public class User {
  @TableId(type = IdType.AUTO)
  private Long id;

  private String username;
  private String passwordHash;
  private String displayName;
  private String role;
  private Integer enabled;
  private Integer tokenVersion;
  private java.time.LocalDateTime createdAt;
}
