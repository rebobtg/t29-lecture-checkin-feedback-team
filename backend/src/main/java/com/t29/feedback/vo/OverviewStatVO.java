package com.t29.feedback.vo;

import lombok.Data;

import java.math.BigDecimal;

/** 平台概览。总体到场率按"总签到 ÷ 总有效报名"，不是各场到场率的平均值。 */
@Data
public class OverviewStatVO {
    private long lectureTotal;
    private long ongoingLectureCount;
    private long registrationTotal;
    private long checkinTotal;
    private BigDecimal attendanceRate;
    private long feedbackTotal;
    private BigDecimal avgRating;
    private boolean hasData;
}
