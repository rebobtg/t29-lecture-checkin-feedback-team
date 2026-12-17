package com.t29.feedback.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** 反馈详情。比列表多回复全文、回复人与场地信息。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class FeedbackDetailVO extends FeedbackVO {
    private String lectureStatus;
    private String venueName;
    private String replyContent;
    @com.fasterxml.jackson.annotation.JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime replyTime;
    private String replierName;
    /** 该场平均分，详情页展示用；列表不填该字段，避免为每行多查一次 */
    private BigDecimal avgRatingOfLecture;
}
