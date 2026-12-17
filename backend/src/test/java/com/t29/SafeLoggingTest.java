package com.t29;

import static org.junit.jupiter.api.Assertions.*;

import com.t29.common.GlobalExceptionHandler;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

@ExtendWith(OutputCaptureExtension.class)
class SafeLoggingTest {
  @Test
  void deniedOperationLogsOnlyStatusAndBusinessCode(CapturedOutput output) {
    new GlobalExceptionHandler().business(
        new com.t29.common.BusinessException(403, "fake-private-content"));
    assertTrue(output.getAll().contains("40300"));
    assertFalse(output.getAll().contains("fake-private-content"));
  }

  @Test
  void systemErrorsRetainDiagnosticsWithoutPrintingExceptionPayloads(CapturedOutput output) {
    var failure = new IllegalStateException("password=mock-private-value",
        new RuntimeException("Bearer fake-sensitive-token"));
    var response = new GlobalExceptionHandler().unexpected(failure);
    assertEquals(500, response.getStatusCode().value());
    String diagnostics = output.getAll();
    assertTrue(diagnostics.contains("IllegalStateException"));
    assertFalse(diagnostics.contains("mock-private-value"));
    assertFalse(diagnostics.contains("fake-sensitive-token"));
    assertFalse(response.toString().contains("mock-private-value"));
  }
}
