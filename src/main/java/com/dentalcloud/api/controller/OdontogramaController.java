package com.dentalcloud.api.controller;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import com.dentalcloud.api.service.OdontogramaService;
import com.dentalcloud.api.service.mapper.StatusMapper;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@lombok.RequiredArgsConstructor
@RequestMapping("/api/v1")
public class OdontogramaController {
  private final OdontogramaService service;

  @GetMapping("/patients/{id}/odontograms")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> history(@PathVariable UUID id) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.history(id)));
  }

  @PostMapping("/patients/{id}/odontograms")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> create(
      @PathVariable UUID id, @Valid @RequestBody OdontogramaRequestDto request) {
    return ResponseEntity.status(201).body(StatusMapper.output(service.create(id, request)));
  }
}
