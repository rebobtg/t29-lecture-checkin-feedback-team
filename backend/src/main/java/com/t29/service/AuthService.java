package com.t29.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.t29.common.BusinessException;
import com.t29.common.OperationLog;
import com.t29.dto.Requests.*;
import com.t29.entity.User;
import com.t29.mapper.UserMapper;
import com.t29.security.*;
import com.t29.vo.UserVO;
import java.time.Clock;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
  private final Clock clock;
  private final UserMapper users;
  private final BCryptPasswordEncoder encoder;
  private final JwtService jwt;

  private void checkPasswordLength(String password) {
    if (password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72)
      throw new BusinessException(400, "密码的 UTF-8 长度不能超过72字节");
  }

  public record LoginVO(String token, UserVO user) {}

  public UserVO register(Register r) {
    checkPasswordLength(r.password());
    User u = new User();
    u.setUsername(r.username());
    u.setPasswordHash(encoder.encode(r.password()));
    u.setDisplayName(r.displayName());
    u.setRole("STUDENT");
    u.setEnabled(1);
    u.setTokenVersion(0);
    u.setCreatedAt(LocalDateTime.now(clock).withNano(0));
    users.insert(u);
    OperationLog.committed("学生注册成功 userId={}", u.getId());
    return UserVO.of(u);
  }

  public LoginVO login(Login r) {
    checkPasswordLength(r.password());
    User u = users.selectOne(new LambdaQueryWrapper<User>().eq(User::getUsername, r.username()));
    if (u == null || !encoder.matches(r.password(), u.getPasswordHash()))
      throw new BusinessException(401, "用户名或密码错误");
    if (u.getEnabled() != 1) throw new BusinessException(403, "账号已停用，请联系管理员");
    return new LoginVO(jwt.issue(u), UserVO.of(u));
  }

  @Transactional(rollbackFor = Exception.class)
  public void password(Password r) {
    checkPasswordLength(r.oldPassword());
    checkPasswordLength(r.newPassword());
    User u = users.lock(CurrentUser.id());
    if (!encoder.matches(r.oldPassword(), u.getPasswordHash()))
      throw new BusinessException(400, "原密码不正确");
    if (encoder.matches(r.newPassword(), u.getPasswordHash()))
      throw new BusinessException(400, "新密码不能与原密码相同");
    u.setPasswordHash(encoder.encode(r.newPassword()));
    u.setTokenVersion(u.getTokenVersion() + 1);
    users.updateById(u);
    OperationLog.committed("修改密码并撤销旧凭证 userId={}", u.getId());
  }
}
