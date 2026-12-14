package com.dentalcloud.api.controller;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import com.dentalcloud.api.service.ConsentimientoService;
import com.dentalcloud.api.service.mapper.StatusMapper;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@lombok.RequiredArgsConstructor
@RequestMapping("/api/v1")
public class ConsentimientoController {
  private final ConsentimientoService service;

  @GetMapping("/patients/{id}/consents")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> list(@PathVariable UUID id) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.list(id)));
  }

  @PostMapping("/patients/{id}/consents")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> create(
      @PathVariable UUID id, @Valid @RequestBody ConsentimientoRequestDto request) {
    return ResponseEntity.status(201).body(StatusMapper.output(service.create(id, request)));
  }

  @GetMapping("/consent-templates")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> templates() {
    return ResponseEntity.status(200).body(StatusMapper.output(service.templates()));
  }

  @PostMapping("/consent-templates")
  @PreAuthorize("hasAnyRole('ADMIN')")
  public ResponseEntity<?> addTemplate(@Valid @RequestBody PlantillaRequestDto request) {
    return ResponseEntity.status(201).body(StatusMapper.output(service.addTemplate(request)));
  }

  @GetMapping("/consent-templates/{id}")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> template(@PathVariable UUID id) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.template(id)));
  }

  @PutMapping("/consent-templates/{id}")
  @PreAuthorize("hasAnyRole('ADMIN')")
  public ResponseEntity<?> editTemplate(
      @PathVariable UUID id, @Valid @RequestBody PlantillaRequestDto request) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.editTemplate(id, request)));
  }

  @DeleteMapping("/consent-templates/{id}")
  @PreAuthorize("hasAnyRole('ADMIN')")
  public ResponseEntity<?> deleteTemplate(@PathVariable UUID id) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.deleteTemplate(id)));
  }
}
