package com.t29.feedback.vo;

import lombok.Data;

import java.time.LocalDateTime;

/** 反馈管理页的讲座下拉项（辅助接口，不是答辩必列的 10 个业务接口之一）。 */
@Data
public class ManageableLectureVO {
    private Long lectureId;
    private String title;
    private String status;
    @com.fasterxml.jackson.annotation.JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    private String venueName;
    /** 该场反馈条数，前端据此默认选中"有反馈"的讲座，避免一进来就是空列表 */
    private long feedbackCount;
}
