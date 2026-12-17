package com.t29.feedback.service;

import com.t29.feedback.vo.row.RatingCountRow;
import java.math.*;
import java.util.*;

final class StatMath {
    private StatMath() {}

    static BigDecimal percent(long numerator,long denominator) {
        return denominator == 0 ? null : BigDecimal.valueOf(numerator).movePointRight(2)
            .divide(BigDecimal.valueOf(denominator),1,RoundingMode.HALF_UP);
    }

    static BigDecimal average(long sum,long count) {
        return count == 0 ? null : BigDecimal.valueOf(sum).divide(BigDecimal.valueOf(count),1,RoundingMode.HALF_UP);
    }

    static List<Long> distribution(List<RatingCountRow> rows) {
        var counts = new ArrayList<>(Collections.nCopies(5,0L));
        for (var row : rows) counts.set(row.getRating()-1,row.getCnt());
        return counts;
    }
}
