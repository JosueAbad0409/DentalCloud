package com.dentalcloud.api.controller;

import org.springframework.web.bind.annotation.*;

@RestController
@lombok.RequiredArgsConstructor
public class HealthController {
  private final org.springframework.jdbc.core.JdbcTemplate db;

  @GetMapping("/health")
  public java.util.Map<String, Boolean> health() {
    return java.util.Map.of(
        "ok",
        db.queryForObject("select count(*)=1 from dental.configuracion_clinica", Boolean.class));
  }

  @GetMapping("/api/docs/")
  public org.springframework.http.ResponseEntity<Void> docs() {
    return org.springframework.http.ResponseEntity.status(302)
        .location(java.net.URI.create("/api/docs"))
        .build();
  }
}
