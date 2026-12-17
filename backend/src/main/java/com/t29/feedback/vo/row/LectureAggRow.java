package com.t29.feedback.vo.row;

import lombok.Data;

/**
 * 一场讲座的聚合原值。SQL 只做加法与计数，比率统一在 Java 用 BigDecimal 算，
 * 避免 MySQL 与 H2 的 ROUND 行为差异导致核算表对不上。
 */
@Data
public class LectureAggRow {
    private Long lectureId;
    private Long registrationBase;
    private Long checkinCount;
    private Long absentCount;
    private Long feedbackCount;
    private Long ratingSum;
    private Long repliedCount;
}
