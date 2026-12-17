package com.t29.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.t29.entity.User;

public interface UserMapper extends BaseMapper<User> {
  @org.apache.ibatis.annotations.Select("SELECT * FROM sys_user WHERE id=#{id} FOR UPDATE")
  User lock(long id);
}
