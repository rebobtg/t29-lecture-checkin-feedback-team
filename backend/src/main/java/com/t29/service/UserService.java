package com.t29.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.t29.common.BusinessException;
import com.t29.common.OperationLog;
import com.t29.dto.Requests.UserUpdate;
import com.t29.entity.User;
import com.t29.mapper.UserMapper;
import com.t29.security.CurrentUser;
import com.t29.vo.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {
  private final UserMapper users;

  public PageVO<UserVO> list(long page, long size, String keyword) {
    CurrentUser.requireAdmin();
    var q = new LambdaQueryWrapper<User>();
    if (keyword != null && !keyword.isBlank())
      q.and(w -> w.like(User::getUsername, keyword).or().like(User::getDisplayName, keyword));
    q.orderByAsc(User::getId);
    var p = users.selectPage(new Page<User>(page, size), q);
    return new PageVO<>(p.getRecords().stream().map(UserVO::of).toList(), p.getTotal(), page, size);
  }

  @Transactional(rollbackFor = Exception.class)
  public void update(long id, UserUpdate r) {
    CurrentUser.requireAdmin();
    if (id == CurrentUser.id()) throw new BusinessException(409, "不能在此修改自己的权限或账号状态");
    User u = users.lock(id);
    if (u == null) throw new BusinessException(404, "用户不存在");
    u.setRole(r.role());
    u.setEnabled(r.enabled());
    u.setTokenVersion(u.getTokenVersion() + 1);
    users.updateById(u);
    OperationLog.committed("管理员更新用户 actorId={} targetId={}", CurrentUser.id(), id);
  }
}
