package com.t29.mapper;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.t29.feedback.vo.MyLectureStatVO;
import com.t29.feedback.vo.row.*;
import java.time.LocalDateTime;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface StatisticsMapper {
    LectureAggRow aggregate(@Param("lecture") long lecture);
    List<LectureAggRow> batch(@Param("ids") List<Long> ids);
    List<RatingCountRow> ratings(@Param("lecture") long lecture);
    OverviewRow overview();
    List<TrendRow> trend(@Param("start") LocalDateTime start, @Param("end") LocalDateTime end);
    IPage<MyLectureStatVO> mine(IPage<?> page, @Param("owner") long owner, @Param("status") String status);
}
