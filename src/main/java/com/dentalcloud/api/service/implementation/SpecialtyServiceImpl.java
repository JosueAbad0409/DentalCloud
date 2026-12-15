package com.dentalcloud.api.service.implementation;

import static com.dentalcloud.api.exception.ApiException.*;

import com.dentalcloud.api.dto.request.SpecialtyRequestDto;
import com.dentalcloud.api.repository.*;
import com.dentalcloud.api.service.SpecialtyService;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@lombok.RequiredArgsConstructor
public class SpecialtyServiceImpl implements SpecialtyService {
  private final DentalRepository db;
  private final EspecialidadesRepository catalog;

  public Object list() {
    return catalog.list();
  }

  public Object save(UUID id, SpecialtyRequestDto input) {
    db.audit();
    String name = input.nombre().replaceAll("(?U)\\s+", " ").strip();
    require(!name.isEmpty(), "Escribe el nombre de la especialidad");
    if (id != null) catalog.lock(id);
    Row existing = catalog.named(name);
    if (existing != null && !existing.id().equals(id)) {
      check(
          id == null && Boolean.FALSE.equals(existing.get("activo")),
          409,
          "Ya existe una especialidad con ese nombre");
      id = existing.id();
    }
    return catalog.save(id, name);
  }

  public Object archive(UUID id) {
    db.audit();
    catalog.lock(id);
    check(
        !catalog.assigned(id),
        409,
        "Hay perfiles con esta especialidad. Reasígnalos en Usuarios antes de retirarla.");
    return catalog.archive(id);
  }
}
