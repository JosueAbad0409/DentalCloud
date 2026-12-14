package com.dentalcloud.api.controller;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import com.dentalcloud.api.service.ArchivoService;
import com.dentalcloud.api.service.mapper.StatusMapper;
import jakarta.validation.Valid;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@lombok.RequiredArgsConstructor
@RequestMapping("/api/v1")
public class ArchivoController {
  private final ArchivoService service;

  @GetMapping("/patients/{id}/files")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> list(@PathVariable UUID id, @RequestParam Map<String, String> query) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.list(id, query)));
  }

  @PostMapping("/patients/{id}/files")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> upload(
      @PathVariable UUID id,
      @RequestParam Map<String, String> query,
      @RequestParam("files") List<MultipartFile> files) {
    return ResponseEntity.status(201).body(StatusMapper.output(service.upload(id, query, files)));
  }

  @GetMapping("/files/{id}/preview")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> preview(@PathVariable UUID id) {
    return service.preview(id);
  }

  @GetMapping("/files/{id}/download")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> download(@PathVariable UUID id) {
    return service.download(id);
  }

  @PatchMapping("/files/{id}")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> edit(
      @PathVariable UUID id, @Valid @RequestBody ArchivoRequestDto request) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.edit(id, request)));
  }

  @DeleteMapping("/files/{id}")
  @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
  public ResponseEntity<?> delete(@PathVariable UUID id) {
    return ResponseEntity.status(200).body(StatusMapper.output(service.delete(id)));
  }
}
