package com.dentalcloud.api.controller;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import com.dentalcloud.api.service.DoctorService;
import com.dentalcloud.api.service.mapper.StatusMapper;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@lombok.RequiredArgsConstructor
@RequestMapping("/api/v1")
public class DoctorController {
  private final DoctorService service;

  @GetMapping("/doctors")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','RECEPCION')")
  public ResponseEntity<?> list() {
    return ResponseEntity.status(200).body(StatusMapper.output(service.list()));
  }

  @PostMapping("/doctors")
  @PreAuthorize("hasAnyRole('ADMIN')")
  public ResponseEntity<?> create(@Valid @RequestBody DoctorRequestDto request) {
    return ResponseEntity.status(201).body(StatusMapper.output(service.create(request)));
  }

  @PutMapping("/doctors/{id}")
  @PreAuthorize("hasAnyRole('ADMIN')")
  public ResponseEntity<?> update(
      @PathVariable UUID id, @Valid @RequestBody DoctorRequestDto request) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.update(id, request)));
  }

  @DeleteMapping("/doctors/{id}")
  @PreAuthorize("hasAnyRole('ADMIN')")
  public ResponseEntity<?> delete(@PathVariable UUID id) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.delete(id)));
  }
}
