package com.t29.service;

import com.t29.common.BusinessException;
import java.util.Map;

public class LecturePolicy {
  private static final Map<String, String> NEXT =
      Map.of(
          "DRAFT:PUBLISH",
          "REG_OPEN",
          "REG_OPEN:OPEN_CHECKIN",
          "CHECKIN_OPEN",
          "CHECKIN_OPEN:START",
          "IN_PROGRESS",
          "IN_PROGRESS:FINISH",
          "FEEDBACK_OPEN",
          "FEEDBACK_OPEN:CLOSE",
          "CLOSED");

  public static String next(String from, String action) {
    if ("CANCEL".equals(action)
        && java.util.Set.of("DRAFT", "REG_OPEN", "CHECKIN_OPEN").contains(from)) return "CANCELLED";
    String to = NEXT.get(from + ":" + action);
    if (to == null) throw new BusinessException(409, "当前阶段不允许该操作，请刷新讲座状态");
    return to;
  }
}
