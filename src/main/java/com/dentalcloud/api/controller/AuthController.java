package com.dentalcloud.api.controller;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import com.dentalcloud.api.service.AuthService;
import com.dentalcloud.api.service.mapper.StatusMapper;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@lombok.RequiredArgsConstructor
@RequestMapping("/api/v1")
public class AuthController {
  private final AuthService service;

  @PostMapping("/auth/login")
  public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDto request) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.login(request)));
  }

  @PostMapping("/auth/refresh")
  public ResponseEntity<?> refresh(@Valid @RequestBody RefreshRequestDto request) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.refresh(request)));
  }

  @PostMapping("/auth/logout")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','RECEPCION')")
  public ResponseEntity<?> logout() {
    return ResponseEntity.status(200).body(StatusMapper.output(service.logout()));
  }

  @GetMapping("/auth/me")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','RECEPCION')")
  public ResponseEntity<?> me() {
    return ResponseEntity.status(200).body(StatusMapper.output(service.me()));
  }

  @PostMapping("/auth/forgot-password")
  public ResponseEntity<?> forgot(@Valid @RequestBody ForgotRequestDto request) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.forgot(request)));
  }

  @PostMapping("/auth/verify-reset-code")
  public ResponseEntity<?> verify(@Valid @RequestBody VerifyRequestDto request) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.verify(request)));
  }

  @PostMapping("/auth/reset-password")
  public ResponseEntity<?> reset(@Valid @RequestBody ResetRequestDto request) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.reset(request)));
  }

  @PatchMapping("/auth/change-password")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','RECEPCION')")
  public ResponseEntity<?> change(@Valid @RequestBody ChangeRequestDto request) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.change(request)));
  }
}
