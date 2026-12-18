package com.t29.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.t29.entity.Lecture;
import com.t29.registration.*;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.*;

public interface RegistrationMapper extends BaseMapper<Registration> {
  String VIEW = """
      SELECT r.id, r.lecture_id, r.student_id, u.display_name student_name,
             l.title lecture_title, l.status lecture_status, v.name venue_name,
             r.status, r.eligible_at_cutoff, r.created_at, c.checked_at,
             l.registration_deadline, l.checkin_open_at, l.start_at, l.feedback_deadline
        FROM lecture_registration r JOIN lecture l ON l.id=r.lecture_id
        JOIN sys_user u ON u.id=r.student_id JOIN venue v ON v.id=l.venue_id
        LEFT JOIN lecture_checkin c ON c.registration_id=r.id
      """;

  @Select("SELECT * FROM lecture_registration WHERE lecture_id=#{lectureId} AND student_id=#{studentId} FOR UPDATE")
  Registration lockStudent(@Param("lectureId") long lectureId, @Param("studentId") long studentId);

  @Select("SELECT * FROM lecture_registration WHERE id=#{id} FOR UPDATE")
  Registration lockRegistration(long id);

  // 子查询只定位讲座；外层行锁与其他写操作一致，先讲座后报名。
  @Select("SELECT * FROM lecture WHERE id=(SELECT lecture_id FROM lecture_registration WHERE id=#{id}) FOR UPDATE")
  Lecture lockLectureByRegistration(long id);

  @Insert("""
      INSERT INTO participation_process_record(registration_id,actor_id,action,remark,created_at)
      SELECT id,#{actorId},#{action},#{remark},#{createdAt}
      FROM lecture_registration WHERE lecture_id=#{lectureId} AND status=#{previous}
      """)
  int recordBatch(RegistrationBatch batch);

  @Update("""
      UPDATE lecture_registration
      SET status=#{target}, eligible_at_cutoff=#{eligible}, version=version+1
      WHERE lecture_id=#{lectureId} AND status=#{previous}
      """)
  int transitionBatch(RegistrationBatch batch);

  @Select(VIEW + " WHERE r.id=#{id}")
  RegistrationView detail(long id);

  @Select("<script>" + VIEW + """
      <where>
        <if test="student != null">AND r.student_id=#{student}</if>
        <if test="lecture != null">AND r.lecture_id=#{lecture}</if>
        <if test="status != null">AND r.status=#{status}</if>
        <if test="checked">AND c.id IS NOT NULL</if>
      </where> ORDER BY r.created_at DESC,r.id DESC
      </script>
      """)
  IPage<RegistrationView> search(Page<RegistrationView> page, @Param("student") Long student,
      @Param("lecture") Long lecture, @Param("status") String status, @Param("checked") boolean checked);

  @Select("""
      SELECT COUNT(*) total, COUNT(CASE WHEN status='REGISTERED' THEN 1 END) registered,
             COUNT(CASE WHEN status='CHECKED_IN' THEN 1 END) checked_in,
             COUNT(CASE WHEN status='ATTENDED' THEN 1 END) attended,
             COUNT(CASE WHEN status='NO_SHOW' THEN 1 END) no_show,
             COUNT(CASE WHEN status='CANCELLED' THEN 1 END) cancelled
        FROM lecture_registration WHERE student_id=#{id}
      """)
  ParticipationOverview mineStats(long id);

  @Select(VIEW + """
      WHERE r.student_id=#{student} AND r.status IN ('REGISTERED','CHECKED_IN')
        AND l.status IN ('REG_OPEN','CHECKIN_OPEN') AND l.start_at >= #{now}
      ORDER BY l.start_at,l.id LIMIT 1
      """)
  RegistrationView nextUpcoming(@Param("student") long student, @Param("now") LocalDateTime now);

  @Insert("INSERT INTO lecture_checkin(registration_id,checked_at) VALUES(#{id},#{now})")
  void insertCheckin(@Param("id") long id, @Param("now") LocalDateTime now);

  @Insert("""
      INSERT INTO participation_process_record(registration_id,actor_id,action,remark,created_at)
      VALUES(#{id},#{actor},#{action},#{remark},#{now})
      """)
  void record(@Param("id") long id, @Param("actor") long actor, @Param("action") String action,
      @Param("remark") String remark, @Param("now") LocalDateTime now);

  @Select("""
      SELECT p.id,p.actor_id,u.display_name actor_name,p.action,p.remark,p.created_at
        FROM participation_process_record p JOIN sys_user u ON u.id=p.actor_id
       WHERE p.registration_id=#{id} ORDER BY p.created_at,p.id
      """)
  List<ParticipationRecord> history(long id);
}
