package com.dentalcloud.api.controller;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import com.dentalcloud.api.service.AuditoriaService;
import com.dentalcloud.api.service.mapper.StatusMapper;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@lombok.RequiredArgsConstructor
@RequestMapping("/api/v1")
public class AuditoriaController {
  private final AuditoriaService service;

  @GetMapping("/audit-logs")
  @PreAuthorize("hasAnyRole('ADMIN')")
  public ResponseEntity<?> list(@RequestParam Map<String, String> query) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.list(query)));
  }
}
