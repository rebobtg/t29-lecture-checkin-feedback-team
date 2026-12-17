package com.t29.feedback.vo;

import lombok.Data;

import java.math.BigDecimal;

/** 日期趋势的一个点。后端只返回有数据的日期，不补零，补零由前端决定。 */
@Data
public class TrendPointVO {
    /** day 粒度：2026-11-06；week 粒度：该周周一日期 */
    private String date;
    /** 展示用短标签，前端直接放到横轴 */
    private String label;
    private long lectureCount;
    private long registrationCount;
    private long checkinCount;
    private BigDecimal attendanceRate;
}
