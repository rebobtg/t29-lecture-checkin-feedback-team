package com.t29.feedback.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/** 单场统计。零分母的两个比率返回 null，配合 hasData 让前端显示"暂无数据"。 */
@Data
public class LectureStatVO {
    private Long lectureId;
    private String lectureTitle;
    private String lectureStatus;

    private long registrationBase;
    private long checkinCount;
    private long absentCount;
    private BigDecimal attendanceRate;

    private long feedbackCount;
    private BigDecimal feedbackRate;
    private BigDecimal avgRating;
    private List<Long> ratingDistribution;

    private boolean hasData;
}
