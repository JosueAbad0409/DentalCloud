package com.dentalcloud.api.controller;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import com.dentalcloud.api.service.ConsultaService;
import com.dentalcloud.api.service.mapper.StatusMapper;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@lombok.RequiredArgsConstructor
@RequestMapping("/api/v1")
public class ConsultaController {
  private final ConsultaService service;

  @PostMapping("/consultations")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> create(@Valid @RequestBody ConsultaRequestDto request) {
    return ResponseEntity.status(201).body(StatusMapper.output(service.create(request)));
  }

  @GetMapping("/consultations/{id}")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> find(@PathVariable UUID id) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.find(id)));
  }

  @GetMapping("/patients/{id}/clinical-entries")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> history(@PathVariable UUID id) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.history(id)));
  }

  @PostMapping("/patients/{id}/clinical-entries")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> addEntry(
      @PathVariable UUID id, @Valid @RequestBody EntradaRequestDto request) {
    return ResponseEntity.status(201).body(StatusMapper.output(service.addEntry(id, request)));
  }

  @GetMapping("/patients/{id}/clinical-entries/{child}")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> findEntry(@PathVariable UUID id, @PathVariable UUID child) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.findEntry(id, child)));
  }

  @PutMapping("/patients/{id}/clinical-entries/{child}")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> editEntry(
      @PathVariable UUID id,
      @PathVariable UUID child,
      @Valid @RequestBody EntradaRequestDto request) {
    return ResponseEntity.status(200)
        .body(StatusMapper.output(service.editEntry(id, child, request)));
  }

  @DeleteMapping("/patients/{id}/clinical-entries/{child}")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> deleteEntry(@PathVariable UUID id, @PathVariable UUID child) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.deleteEntry(id, child)));
  }
}
