package com.t29.feedback.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 反馈列表项。带讲座标题，避免前端只显示一串 ID。 */
@Data
public class FeedbackVO {
    private Long id;
    private Long lectureId;
    private String lectureTitle;
    @com.fasterxml.jackson.annotation.JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lectureStartTime;
    /** 由后端填入，前端不用来判断权限，仅供展示与自查 */
    private Long studentId;
    private Integer rating;
    private String content;
    @com.fasterxml.jackson.annotation.JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;
    private Boolean replied;
    private String replySummary;
    private String studentName;
    private String studentNo;
}
