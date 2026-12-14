package com.dentalcloud.api.service.implementation;

import static com.dentalcloud.api.exception.ApiException.*;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import com.dentalcloud.api.service.*;
import com.dentalcloud.api.service.mapper.*;
import java.time.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@lombok.RequiredArgsConstructor
@Transactional
public class DoctorServiceImpl implements DoctorService {
  private final DentalRepository db;
  private final DoctoresRepository doctors;
  private final ModelMapper mapper;

  private Row change(UUID id, Row data) {
    var d = db.update("doctores", id, data);
    if (Boolean.FALSE.equals(d.get("activo")))
      db.run(
          "update tokens_sesion set revocado_el=now() where usuario_id in(select id from usuarios where doctor_id=?) and revocado_el is null",
          id);
    return d;
  }

  @Override
  public Object list() {
    db.audit();
    return mapper.list(doctors.findByActivoTrueOrderByNombre());
  }

  @Override
  public Object create(DoctorRequestDto request) {
    db.audit();
    Row b = db.body(request);
    return db.insert("doctores", b);
  }

  @Override
  public Object update(UUID id, DoctorRequestDto request) {
    db.audit();
    Row b = db.body(request);
    return change(id, b);
  }

  @Override
  public Object delete(UUID id) {
    db.audit();
    return change(id, Row.of("activo", false));
  }
}
