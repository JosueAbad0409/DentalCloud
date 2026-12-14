package com.dentalcloud.api.controller;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import com.dentalcloud.api.service.ReporteService;
import com.dentalcloud.api.service.mapper.StatusMapper;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@lombok.RequiredArgsConstructor
@RequestMapping("/api/v1")
public class ReporteController {
  private final ReporteService service;

  @GetMapping("/dashboard/summary")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','RECEPCION')")
  public ResponseEntity<?> dashboard() {
    return ResponseEntity.status(200).body(StatusMapper.output(service.dashboard()));
  }

  @GetMapping("/notifications/summary")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','RECEPCION')")
  public ResponseEntity<?> notifications() {
    return ResponseEntity.status(200).body(StatusMapper.output(service.notifications()));
  }

  @GetMapping("/reports/production")
  @PreAuthorize("hasAnyRole('ADMIN')")
  public ResponseEntity<?> production(@RequestParam Map<String, String> query) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.production(query)));
  }

  @GetMapping("/reports/export/invoices.csv")
  @PreAuthorize("hasAnyRole('ADMIN')")
  public ResponseEntity<?> invoicesCsv(@RequestParam Map<String, String> query) {
    return service.invoicesCsv(query);
  }

  @GetMapping("/reports/export/patients.csv")
  @PreAuthorize("hasAnyRole('ADMIN')")
  public ResponseEntity<?> patientsCsv() {
    return service.patientsCsv();
  }
}
