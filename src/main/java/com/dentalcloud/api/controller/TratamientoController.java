package com.dentalcloud.api.controller;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import com.dentalcloud.api.service.TratamientoService;
import com.dentalcloud.api.service.mapper.StatusMapper;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@lombok.RequiredArgsConstructor
@RequestMapping("/api/v1")
public class TratamientoController {
  private final TratamientoService service;

  @GetMapping("/treatment-categories")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','RECEPCION')")
  public ResponseEntity<?> categories() {
    return ResponseEntity.status(200).body(StatusMapper.output(service.categories()));
  }

  @GetMapping("/treatments")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','RECEPCION')")
  public ResponseEntity<?> list(@RequestParam Map<String, String> query) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.list(query)));
  }

  @PostMapping("/treatments")
  @PreAuthorize("hasAnyRole('ADMIN')")
  public ResponseEntity<?> create(@Valid @RequestBody TratamientoRequestDto request) {
    return ResponseEntity.status(201).body(StatusMapper.output(service.create(request)));
  }

  @PutMapping("/treatments/{id}")
  @PreAuthorize("hasAnyRole('ADMIN')")
  public ResponseEntity<?> update(
      @PathVariable UUID id, @Valid @RequestBody TratamientoRequestDto request) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.update(id, request)));
  }

  @DeleteMapping("/treatments/{id}")
  @PreAuthorize("hasAnyRole('ADMIN')")
  public ResponseEntity<?> delete(@PathVariable UUID id) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.delete(id)));
  }

  @PatchMapping("/treatments/{id}/toggle")
  @PreAuthorize("hasAnyRole('ADMIN')")
  public ResponseEntity<?> toggle(@PathVariable UUID id) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.toggle(id)));
  }

  @GetMapping("/cie10")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> codes(@RequestParam Map<String, String> query) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.codes(query)));
  }
}
