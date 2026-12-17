package com.t29.common;

import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.*;
import org.springframework.http.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
  @ExceptionHandler(BusinessException.class)
  public ResponseEntity<?> business(BusinessException e) {
    if (e.getStatus() == 401 || e.getStatus() == 403 || e.getStatus() == 409) {
      log.warn("请求被拒绝 status={} code={}", e.getStatus(), e.getCode());
    }
    return ResponseEntity.status(e.getStatus()).body(Result.error(e.getCode(), e.getMessage()));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<?> validation(MethodArgumentNotValidException e) {
    return bad(
        e.getBindingResult().getFieldErrors().stream()
            .map(x -> x.getField() + ": " + x.getDefaultMessage())
            .distinct()
            .sorted()
            .reduce((a, b) -> a + "；" + b)
            .orElse("参数不合法"));
  }

  @ExceptionHandler({
    HttpMessageNotReadableException.class,
    MethodArgumentTypeMismatchException.class,
    MissingServletRequestParameterException.class,
    ConstraintViolationException.class
  })
  public ResponseEntity<?> invalid(Exception e) {
    return bad("参数格式或类型不正确，请检查必填项、日期与枚举值");
  }

  @ExceptionHandler(DuplicateKeyException.class)
  public ResponseEntity<?> duplicate(Exception e) {
    return ResponseEntity.status(409).body(Result.error(40900, "记录重复，请勿重复提交"));
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<?> relation(Exception e) {
    return ResponseEntity.status(409).body(Result.error(40900, "数据被引用或不符合数据库约束"));
  }

  @ExceptionHandler({org.springframework.web.servlet.resource.NoResourceFoundException.class,
      org.springframework.web.servlet.NoHandlerFoundException.class})
  public ResponseEntity<?> notFound(Exception e) {
    return ResponseEntity.status(404).body(Result.error(40400, "接口不存在"));
  }

  @ExceptionHandler(org.springframework.web.HttpRequestMethodNotSupportedException.class)
  public ResponseEntity<?> method(Exception e) {
    return ResponseEntity.status(405).body(Result.error(40500, "请求方法不支持"));
  }

  @ExceptionHandler(org.springframework.web.HttpMediaTypeNotSupportedException.class)
  public ResponseEntity<?> media(Exception e) {
    return ResponseEntity.status(415).body(Result.error(41500, "请使用 application/json 请求体"));
  }

  @ExceptionHandler(org.springframework.dao.ConcurrencyFailureException.class)
  public ResponseEntity<?> concurrent(Exception e) {
    return ResponseEntity.status(409).body(Result.error(40900, "操作冲突，请刷新后重试"));
  }

  @ExceptionHandler(Exception.class)
  public ResponseEntity<?> unexpected(Exception e) {
    // 异常消息和嵌套异常可能携带原始请求或数据库参数，只记录类型和代码位置。
    var location = java.util.Arrays.stream(e.getStackTrace())
        .filter(frame -> frame.getClassName().startsWith("com.t29."))
        .findFirst().map(StackTraceElement::toString).orElse("框架内部");
    log.error("未处理的系统异常 type={} location={}", e.getClass().getName(), location);
    return ResponseEntity.status(500).body(Result.error(50000, "系统暂时不可用，请稍后重试"));
  }

  private ResponseEntity<?> bad(String message) {
    return ResponseEntity.badRequest().body(Result.error(40000, message));
  }
}
