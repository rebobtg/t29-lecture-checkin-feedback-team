package com.t29.security;

import com.t29.common.BusinessException;
import com.t29.entity.User;

public class CurrentUser {
  private static final ThreadLocal<User> LOCAL = new ThreadLocal<>();

  public static void set(User u) {
    LOCAL.set(u);
  }

  public static void clear() {
    LOCAL.remove();
  }

  public static User get() {
    User u = LOCAL.get();
    if (u == null) throw new BusinessException(401, "请先登录");
    return u;
  }

  public static long id() {
    return get().getId();
  }

  public static boolean admin() {
    return "ADMIN".equals(get().getRole());
  }

  public static void manager() {
    if ("STUDENT".equals(get().getRole())) throw new BusinessException(403, "需要主办方或管理员权限");
  }

  public static void requireAdmin() {
    if (!admin()) throw new BusinessException(403, "需要管理员权限");
  }
}
