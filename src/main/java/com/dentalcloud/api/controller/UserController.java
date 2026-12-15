package com.dentalcloud.api.controller;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import com.dentalcloud.api.service.UserService;
import com.dentalcloud.api.service.mapper.StatusMapper;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@lombok.RequiredArgsConstructor
@RequestMapping("/api/v1")
public class UserController {
  private final UserService service;

  @GetMapping("/users")
  @PreAuthorize("hasAnyRole('ADMIN')")
  public ResponseEntity<?> users() {
    return ResponseEntity.status(200).body(StatusMapper.output(service.users()));
  }

  @PostMapping("/users")
  @PreAuthorize("hasAnyRole('ADMIN')")
  public ResponseEntity<?> create(@Valid @RequestBody UserRequestDto request) {
    return ResponseEntity.status(201).body(StatusMapper.output(service.create(request)));
  }

  @PatchMapping("/users/{id}/status")
  @PreAuthorize("hasAnyRole('ADMIN')")
  public ResponseEntity<?> status(
      @PathVariable UUID id, @Valid @RequestBody ActiveRequestDto request) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.status(id, request)));
  }

  @GetMapping("/users/unlinked-doctors")
  @PreAuthorize("hasRole('ADMIN')")
  public Object unlinked() {
    return service.unlinked();
  }

  @PutMapping("/users/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  public Object update(@PathVariable UUID id, @Valid @RequestBody UserEditRequestDto input) {
    return service.update(id, input);
  }
}
