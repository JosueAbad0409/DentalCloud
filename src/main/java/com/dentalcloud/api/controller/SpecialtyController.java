package com.dentalcloud.api.controller;

import com.dentalcloud.api.dto.request.SpecialtyRequestDto;
import com.dentalcloud.api.service.SpecialtyService;
import jakarta.validation.Valid;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@lombok.RequiredArgsConstructor
@RequestMapping("/api/v1/specialties")
@PreAuthorize("hasRole('ADMIN')")
public class SpecialtyController {
  private final SpecialtyService service;

  @GetMapping
  public Object list() {
    return service.list();
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public Object create(@Valid @RequestBody SpecialtyRequestDto input) {
    return service.save(null, input);
  }

  @PutMapping("/{id}")
  public Object update(@PathVariable UUID id, @Valid @RequestBody SpecialtyRequestDto input) {
    return service.save(id, input);
  }

  @DeleteMapping("/{id}")
  public Object archive(@PathVariable UUID id) {
    return service.archive(id);
  }
}
