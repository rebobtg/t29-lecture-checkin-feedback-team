package com.t29.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.t29.feedback.entity.LectureFeedback;
import com.t29.feedback.vo.*;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface FeedbackMapper extends BaseMapper<LectureFeedback> {

    @Select("""
        SELECT r.id FROM lecture_registration r JOIN lecture_checkin c ON c.registration_id=r.id
        WHERE r.lecture_id=#{lectureId} AND r.student_id=#{studentId}
          AND r.status IN ('ATTENDED','CHECKED_IN')
        """)
    Long eligibleRegistration(@Param("lectureId") long lectureId, @Param("studentId") long studentId);

    IPage<FeedbackVO> page(IPage<?> page, @Param("student") Long student, @Param("lecture") Long lecture,
        @Param("title") String title, @Param("rating") Integer rating, @Param("replied") Boolean replied);
    FeedbackDetailVO detail(@Param("id") long id);
    List<PendingLectureVO> pending(@Param("student") long student, @Param("now") LocalDateTime now);
    List<ManageableLectureVO> manageable(@Param("owner") Long owner);
}
