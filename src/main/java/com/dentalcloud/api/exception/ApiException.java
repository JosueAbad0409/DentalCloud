package com.dentalcloud.api.exception;

public class ApiException extends RuntimeException {
  public final int status;

  public ApiException(int status, String message) {
    super(message);
    this.status = status;
  }

  public static void check(boolean valid, int status, String msg) {
    if (!valid) throw new ApiException(status, msg);
  }

  public static void require(boolean valid, String msg) {
    check(valid, 400, msg);
  }

  public static ApiException missing() {
    return new ApiException(404, "Registro no encontrado");
  }
}
