package com.t29.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.t29.entity.Lecture;
import com.t29.vo.LectureVO;
import java.util.*;
import org.apache.ibatis.annotations.*;

public interface LectureMapper extends BaseMapper<Lecture> {
  String BASE =
      "SELECT l.*,v.name venue_name,v.location venue_location,u.display_name organizer_name FROM"
          + " lecture l JOIN venue v ON l.venue_id=v.id JOIN sys_user u ON l.organizer_id=u.id ";

  @Select(BASE + " WHERE l.id=#{id}")
  LectureVO detail(long id);

  @Select(
      "<script>"
          + BASE
          + "<where><if test='owner != null'>l.organizer_id=#{owner}</if><if test='student'> AND"
          + " l.status NOT IN ('DRAFT','CANCELLED')</if><if test='keyword != null and keyword !="
          + " &quot;&quot;'> AND (l.title LIKE CONCAT('%',#{keyword},'%') OR l.speaker LIKE"
          + " CONCAT('%',#{keyword},'%'))</if><if test='status != null and status != &quot;&quot;'>"
          + " AND l.status=#{status}</if><if test='category != null and category != &quot;&quot;'>"
          + " AND l.category=#{category}</if><if test='dayStart != null'> AND l.start_at &gt;="
          + " #{dayStart} AND l.start_at &lt; #{dayEnd}</if></where> ORDER BY l.created_at"
          + " DESC,l.id DESC</script>")
  IPage<LectureVO> search(
      Page<LectureVO> page,
      @Param("owner") Long owner,
      @Param("student") boolean student,
      @Param("keyword") String keyword,
      @Param("status") String status,
      @Param("category") String category,
      @Param("dayStart") java.time.LocalDateTime dayStart,
      @Param("dayEnd") java.time.LocalDateTime dayEnd);

  @Select("SELECT * FROM lecture WHERE id=#{id} FOR UPDATE")
  Lecture lock(long id);

  @Select(
      "<script>SELECT COUNT(*) FROM lecture WHERE venue_id=#{venue} AND id != #{id} AND status NOT"
          + " IN ('DRAFT','CANCELLED','CLOSED') AND checkin_open_at &lt; #{end} AND end_at &gt;"
          + " #{begin}</script>")
  long conflicts(
      @Param("venue") long venue,
      @Param("id") long id,
      @Param("begin") java.time.LocalDateTime begin,
      @Param("end") java.time.LocalDateTime end);

  @Select(
      "SELECT COUNT(*) FROM lecture_registration WHERE lecture_id=#{id} AND status NOT IN"
          + " ('CANCELLED','NO_SHOW')")
  long activeRegistrations(long id);

  @Select(
      "SELECT status,COUNT(*) count FROM lecture WHERE (#{owner} IS NULL OR organizer_id=#{owner})"
          + " GROUP BY status")
  List<Map<String, Object>> overview(@Param("owner") Long owner);

  @Select(
      "SELECT COUNT(*) FROM lecture WHERE venue_id=#{id} AND status NOT IN ('CLOSED','CANCELLED')")
  long venueUse(long id);
}
