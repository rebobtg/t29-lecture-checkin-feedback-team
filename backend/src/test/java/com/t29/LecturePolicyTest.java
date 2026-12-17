package com.t29;

import static org.junit.jupiter.api.Assertions.*;

import com.t29.common.BusinessException;
import com.t29.service.LecturePolicy;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class LecturePolicyTest {
  static final Map<String, String> ALLOWED =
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
          "CLOSED",
          "DRAFT:CANCEL",
          "CANCELLED",
          "REG_OPEN:CANCEL",
          "CANCELLED",
          "CHECKIN_OPEN:CANCEL",
          "CANCELLED");

  static Stream<Arguments> combinations() {
    return Stream.of(
            "DRAFT",
            "REG_OPEN",
            "CHECKIN_OPEN",
            "IN_PROGRESS",
            "FEEDBACK_OPEN",
            "CLOSED",
            "CANCELLED")
        .flatMap(
            s ->
                Stream.of("PUBLISH", "OPEN_CHECKIN", "START", "FINISH", "CLOSE", "CANCEL")
                    .map(a -> Arguments.of(s, a)));
  }

  @ParameterizedTest(name = "{0} + {1}")
  @MethodSource("combinations")
  void permitsOnlyDocumentedTransitions(String from, String action) {
    String expected = ALLOWED.get(from + ":" + action);
    if (expected == null)
      assertThrows(BusinessException.class, () -> LecturePolicy.next(from, action));
    else assertEquals(expected, LecturePolicy.next(from, action));
  }
}
