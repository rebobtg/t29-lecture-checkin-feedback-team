package com.t29.vo;

import com.t29.entity.User;

public record UserVO(Long id, String username, String displayName, String role, Integer enabled) {
  public static UserVO of(User u) {
    return new UserVO(u.getId(), u.getUsername(), u.getDisplayName(), u.getRole(), u.getEnabled());
  }
}
