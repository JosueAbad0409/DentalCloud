package com.dentalcloud.api.controller;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import com.dentalcloud.api.service.PacienteService;
import com.dentalcloud.api.service.mapper.StatusMapper;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@lombok.RequiredArgsConstructor
@RequestMapping("/api/v1")
public class PacienteController {
  private final PacienteService service;

  @GetMapping("/patients")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','RECEPCION')")
  public ResponseEntity<?> list(@RequestParam Map<String, String> query) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.list(query)));
  }

  @PostMapping("/patients")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','RECEPCION')")
  public ResponseEntity<?> create(@Valid @RequestBody PacienteRequestDto request) {
    return ResponseEntity.status(201).body(StatusMapper.output(service.create(request)));
  }

  @GetMapping("/patients/{id}")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','RECEPCION')")
  public ResponseEntity<?> find(@PathVariable UUID id) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.find(id)));
  }

  @PutMapping("/patients/{id}")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','RECEPCION')")
  public ResponseEntity<?> update(
      @PathVariable UUID id, @Valid @RequestBody PacienteRequestDto request) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.update(id, request)));
  }

  @DeleteMapping("/patients/{id}")
  @PreAuthorize("hasAnyRole('ADMIN')")
  public ResponseEntity<?> delete(@PathVariable UUID id) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.delete(id)));
  }
}
