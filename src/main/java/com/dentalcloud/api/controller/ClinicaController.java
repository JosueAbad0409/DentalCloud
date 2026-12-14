package com.dentalcloud.api.controller;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import com.dentalcloud.api.service.ClinicaService;
import com.dentalcloud.api.service.mapper.StatusMapper;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@lombok.RequiredArgsConstructor
@RequestMapping("/api/v1")
public class ClinicaController {
  private final ClinicaService service;

  @GetMapping("/settings")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','RECEPCION')")
  public ResponseEntity<?> settings() {
    return ResponseEntity.status(200).body(StatusMapper.output(service.settings()));
  }

  @PutMapping("/settings")
  @PreAuthorize("hasAnyRole('ADMIN')")
  public ResponseEntity<?> update(@Valid @RequestBody ClinicaRequestDto request) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.update(request)));
  }

  @GetMapping("/settings/schedule")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','RECEPCION')")
  public ResponseEntity<?> schedule() {
    return ResponseEntity.status(200).body(StatusMapper.output(service.schedule()));
  }

  @PutMapping("/settings/schedule")
  @PreAuthorize("hasAnyRole('ADMIN')")
  public ResponseEntity<?> saveSchedule(@Valid @RequestBody AgendaRequestDto request) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.saveSchedule(request)));
  }
}
