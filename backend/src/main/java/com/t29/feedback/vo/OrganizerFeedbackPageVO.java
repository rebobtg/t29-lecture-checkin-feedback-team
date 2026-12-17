package com.t29.feedback.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 主办方反馈分页的完整返回：分页数据 + 顶部概览条。
 * 概览条与列表一起返回，避免前端为显示"平均 4.3 分"再请求一次。
 */
@Data
public class OrganizerFeedbackPageVO {

    private List<FeedbackVO> records;
    private long total;
    private long pageNum;
    private long pageSize;
    private Summary summary;

    @Data
    public static class Summary {
        private long total;
        private long repliedCount;
        private BigDecimal avgRating;
        /** 长度固定 5，下标 0 对应 1 星 */
        private List<Long> ratingDistribution;
    }
}
