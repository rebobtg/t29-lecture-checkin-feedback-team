package com.t29.common;

public record Result<T>(int code, String message, T data) {
  public static <T> Result<T> ok(T data) {
    return new Result<>(0, "操作成功", data);
  }

  public static Result<Void> error(int code, String message) {
    return new Result<>(code, message, null);
  }
}
