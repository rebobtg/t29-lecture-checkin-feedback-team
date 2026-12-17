package com.t29.feedback.vo.row;

import lombok.Data;

@Data
public class OverviewRow {
    private Long lectureTotal;
    private Long ongoingLectureCount;
    private Long registrationTotal;
    private Long checkinTotal;
    private Long feedbackTotal;
    private Long ratingSum;
}
