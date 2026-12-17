package com.t29.feedback.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 待评价讲座。只有"有效签到 + 处于反馈期 + 尚未提交反馈"的记录才会出现。 */
@Data
public class PendingLectureVO {
    private Long lectureId;
    private Long registrationId;
    private String lectureTitle;
    @com.fasterxml.jackson.annotation.JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime lectureStartTime;
    @com.fasterxml.jackson.annotation.JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime checkinTime;
    private String venueName;
    /** 前端直接展示的提示文案，避免前端自己拼时间逻辑 */
    private String hint;
}
