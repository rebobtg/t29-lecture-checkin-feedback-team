package com.t29.security;

import com.t29.common.BusinessException;
import com.t29.entity.User;
import com.t29.mapper.UserMapper;
import io.jsonwebtoken.Claims;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class LoginInterceptor implements HandlerInterceptor {
  private final JwtService jwt;
  private final UserMapper users;

  @Override
  public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) {
    CurrentUser.clear();
    if ("OPTIONS".equals(req.getMethod())) return true;
    String h = req.getHeader("Authorization");
    if (h == null || !h.startsWith("Bearer ")) throw new BusinessException(401, "请携带有效的登录凭证");
    Claims c;
    long id;
    try {
      c = jwt.parse(h.substring(7).trim());
      id = Long.parseLong(c.getSubject());
    } catch (Exception e) {
      throw new BusinessException(401, "登录凭证无效或已过期");
    }
    User u = users.selectById(id);
    if (u == null
        || u.getEnabled() != 1
        || !u.getTokenVersion().equals(c.get("ver", Integer.class)))
      throw new BusinessException(401, "登录状态已失效，请重新登录");
    CurrentUser.set(u);
    return true;
  }

  @Override
  public void afterCompletion(
      HttpServletRequest req, HttpServletResponse res, Object handler, Exception ex) {
    CurrentUser.clear();
  }
}
