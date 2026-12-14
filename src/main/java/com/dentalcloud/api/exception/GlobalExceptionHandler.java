package com.dentalcloud.api.exception;

import java.sql.SQLException;
import java.util.*;
import org.springframework.dao.*;
import org.springframework.http.*;
import org.springframework.web.ErrorResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.*;

@RestControllerAdvice
public class GlobalExceptionHandler {
  @ExceptionHandler(Exception.class)
  public ResponseEntity<?> handle(Exception e) {
    int code = 500;
    String msg = "Error interno";
    if (e instanceof ApiException a) {
      code = a.status;
      msg = a.getMessage();
    } else if (e instanceof org.springframework.security.access.AccessDeniedException) {
      code = 403;
      msg = "Acceso denegado";
    } else if (e instanceof MaxUploadSizeExceededException) {
      code = 413;
      msg = "Máximo 25 MiB por archivo";
    } else if (e instanceof ErrorResponse r) {
      code = r.getStatusCode().value();
      msg = "Solicitud inválida";
    } else if (e instanceof IllegalArgumentException
        || e instanceof java.time.DateTimeException
        || e instanceof MultipartException) {
      code = 400;
      msg = "Datos inválidos";
    } else if (e instanceof DataAccessException d
        && d.getMostSpecificCause() instanceof SQLException s) {
      String state = Objects.toString(s.getSQLState(), "");
      if (Set.of("23505", "23503", "23P01", "40P01", "40001").contains(state)) {
        code = 409;
        msg = "Conflicto con un registro existente";
      } else if (state.startsWith("22") || state.startsWith("23")) {
        code = 400;
        msg = "Datos inconsistentes";
      }
      if (code == 500) System.err.println("PostgreSQL " + state);
    }
    if (code == 500)
      System.err.println(
          "Fallo en API "
              + e.getClass().getSimpleName()
              + " "
              + Arrays.stream(e.getStackTrace())
                  .filter(f -> f.getClassName().startsWith("com.dentalcloud"))
                  .findFirst()
                  .orElse(null));
    return ResponseEntity.status(code).body(Map.of("error", msg));
  }
}
