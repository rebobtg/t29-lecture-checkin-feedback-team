package com.t29.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.t29.entity.StatusLog;

public interface StatusLogMapper extends BaseMapper<StatusLog> {
  @org.apache.ibatis.annotations.Select(
      "SELECT"
          + " l.id,l.business_type,l.from_status,l.to_status,l.actor_id,l.remark,l.created_at,u.display_name"
          + " actor_name,u.role actor_role FROM business_status_log l JOIN sys_user u ON"
          + " u.id=l.actor_id WHERE l.lecture_id=#{id} ORDER BY l.id DESC")
  java.util.List<com.t29.vo.StatusLogVO> lectureLogs(long id);
}
