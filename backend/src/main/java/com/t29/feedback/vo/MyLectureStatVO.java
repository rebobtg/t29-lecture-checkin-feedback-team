package com.t29.feedback.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 主办方讲座统计列表的一行。 */
@Data
public class MyLectureStatVO {
    private Long lectureId;
    private String title;
    private String status;
    @com.fasterxml.jackson.annotation.JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    private String venueName;
    private long registrationBase;
    private long checkinCount;
    private BigDecimal attendanceRate;
    private long feedbackCount;
    private BigDecimal avgRating;
}
