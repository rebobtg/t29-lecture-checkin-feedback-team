package com.t29.feedback.vo.row;

import lombok.Data;

import java.time.LocalDate;

@Data
public class TrendRow {
    private LocalDate statDate;
    private Long lectureCount;
    private Long registrationCount;
    private Long checkinCount;
}
