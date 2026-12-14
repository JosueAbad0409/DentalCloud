package com.dentalcloud.api.controller;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import com.dentalcloud.api.service.CitaService;
import com.dentalcloud.api.service.mapper.StatusMapper;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@lombok.RequiredArgsConstructor
@RequestMapping("/api/v1")
public class CitaController {
  private final CitaService service;

  @GetMapping("/appointments")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','RECEPCION')")
  public ResponseEntity<?> list(@RequestParam Map<String, String> query) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.list(query)));
  }

  @PostMapping("/appointments")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','RECEPCION')")
  public ResponseEntity<?> create(@Valid @RequestBody CitaRequestDto request) {
    return ResponseEntity.status(201).body(StatusMapper.output(service.create(request)));
  }

  @PutMapping("/appointments/{id}")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','RECEPCION')")
  public ResponseEntity<?> update(
      @PathVariable UUID id, @Valid @RequestBody CitaRequestDto request) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.update(id, request)));
  }

  @DeleteMapping("/appointments/{id}")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','RECEPCION')")
  public ResponseEntity<?> cancel(@PathVariable UUID id) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.cancel(id)));
  }

  @PatchMapping("/appointments/{id}/status")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','RECEPCION')")
  public ResponseEntity<?> status(
      @PathVariable UUID id, @Valid @RequestBody EstadoCitaRequestDto request) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.status(id, request)));
  }
}
