package com.dentalcloud.api.controller;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import com.dentalcloud.api.service.PlanService;
import com.dentalcloud.api.service.mapper.StatusMapper;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@lombok.RequiredArgsConstructor
@RequestMapping("/api/v1")
public class PlanController {
  private final PlanService service;

  @GetMapping("/patients/{id}/treatment-plans")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> list(@PathVariable UUID id) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.list(id)));
  }

  @PostMapping("/patients/{id}/treatment-plans")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> create(
      @PathVariable UUID id, @Valid @RequestBody PlanRequestDto request) {
    return ResponseEntity.status(201).body(StatusMapper.output(service.create(id, request)));
  }

  @GetMapping("/patients/{id}/treatment-plans/{child}")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> find(@PathVariable UUID id, @PathVariable UUID child) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.find(id, child)));
  }

  @PutMapping("/patients/{id}/treatment-plans/{child}")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> update(
      @PathVariable UUID id, @PathVariable UUID child, @Valid @RequestBody PlanRequestDto request) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.update(id, child, request)));
  }

  @DeleteMapping("/patients/{id}/treatment-plans/{child}")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> delete(@PathVariable UUID id, @PathVariable UUID child) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.delete(id, child)));
  }

  @PostMapping("/patients/{id}/treatment-plans/{child}/approve")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> approve(@PathVariable UUID id, @PathVariable UUID child) {
    return ResponseEntity.status(201).body(StatusMapper.output(service.approve(id, child)));
  }
}
