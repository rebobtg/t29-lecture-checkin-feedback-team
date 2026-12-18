package com.t29.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.t29.entity.StatusLog;
import com.t29.registration.RegistrationBatch;
import org.apache.ibatis.annotations.Insert;

public interface StatusLogMapper extends BaseMapper<StatusLog> {
  @Insert("""
      INSERT INTO business_status_log(lecture_id,registration_id,business_type,from_status,
                                      to_status,actor_id,remark,created_at)
      SELECT lecture_id,id,'REGISTRATION',status,#{target},#{actorId},#{remark},#{createdAt}
      FROM lecture_registration WHERE lecture_id=#{lectureId} AND status=#{previous}
      """)
  int insertBatch(RegistrationBatch batch);

  @org.apache.ibatis.annotations.Select(
      "SELECT"
          + " l.id,l.registration_id,l.business_type,l.from_status,l.to_status,l.actor_id,l.remark,l.created_at,u.display_name"
          + " actor_name,u.role actor_role FROM business_status_log l JOIN sys_user u ON"
          + " u.id=l.actor_id WHERE l.lecture_id=#{id} ORDER BY l.created_at DESC,l.id DESC")
  java.util.List<com.t29.vo.StatusLogVO> lectureLogs(long id);
}
