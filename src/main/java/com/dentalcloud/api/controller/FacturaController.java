package com.dentalcloud.api.controller;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import com.dentalcloud.api.service.FacturaService;
import com.dentalcloud.api.service.mapper.StatusMapper;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@lombok.RequiredArgsConstructor
@RequestMapping("/api/v1")
public class FacturaController {
  private final FacturaService service;

  @GetMapping("/invoices")
  @PreAuthorize("hasAnyRole('ADMIN','RECEPCION')")
  public ResponseEntity<?> list(@RequestParam Map<String, String> query) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.list(query)));
  }

  @PostMapping("/invoices")
  @PreAuthorize("hasAnyRole('ADMIN','RECEPCION')")
  public ResponseEntity<?> create(@Valid @RequestBody FacturaRequestDto request) {
    return ResponseEntity.status(201).body(StatusMapper.output(service.create(request)));
  }

  @GetMapping("/invoices/{id}")
  @PreAuthorize("hasAnyRole('ADMIN','RECEPCION')")
  public ResponseEntity<?> find(@PathVariable UUID id) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.find(id)));
  }

  @PostMapping("/invoices/{id}/payments")
  @PreAuthorize("hasAnyRole('ADMIN','RECEPCION')")
  public ResponseEntity<?> pay(@PathVariable UUID id, @Valid @RequestBody PagoRequestDto request) {
    return ResponseEntity.status(201).body(StatusMapper.output(service.pay(id, request)));
  }

  @PostMapping("/invoices/{id}/void")
  @PreAuthorize("hasAnyRole('ADMIN')")
  public ResponseEntity<?> cancel(
      @PathVariable UUID id, @Valid @RequestBody AnulacionRequestDto request) {
    return ResponseEntity.status(201).body(StatusMapper.output(service.cancel(id, request)));
  }

  @GetMapping("/billing/cash-register")
  @PreAuthorize("hasAnyRole('ADMIN','RECEPCION')")
  public ResponseEntity<?> cash(@RequestParam Map<String, String> query) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.cash(query)));
  }
}
