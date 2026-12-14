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
public class ConsentimientoServiceImpl implements ConsentimientoService {
  private final DentalRepository db;
  private final PlantillasConsentimientoRepository plantillas;
  private final ConsentimientosPacientesRepository records;
  private final ModelMapper mapper;

  @Override
  public Object list(UUID id) {
    db.audit();
    db.patient(id);
    return mapper.list(records.findByPacienteIdOrderByCreadoElDesc(id));
  }

  @Override
  public Object create(UUID id, ConsentimientoRequestDto request) {
    db.audit();
    Row b = db.body(request);
    db.patient(id);
    var t =
        db.one(
            "select contenido from plantillas_consentimiento where id=? and activo",
            request.plantilla_id());
    return db.insert(
        "consentimientos_pacientes",
        b.with("paciente_id", id).with("contenido", t.str("contenido")));
  }

  @Override
  public Object templates() {
    db.audit();
    return mapper.list(plantillas.findByActivoTrueOrderByNombre());
  }

  @Override
  public Object addTemplate(PlantillaRequestDto request) {
    db.audit();
    Row b = db.body(request);
    return db.insert("plantillas_consentimiento", b);
  }

  @Override
  public Object template(UUID id) {
    db.audit();
    return db.one("select * from plantillas_consentimiento where id=? and activo", id);
  }

  @Override
  public Object editTemplate(UUID id, PlantillaRequestDto request) {
    db.audit();
    Row b = db.body(request);
    db.one("select id from plantillas_consentimiento where id=? and activo for update", id);
    return db.update("plantillas_consentimiento", id, b);
  }

  @Override
  public Object deleteTemplate(UUID id) {
    db.audit();
    return db.update("plantillas_consentimiento", id, Row.of("activo", false));
  }
}
