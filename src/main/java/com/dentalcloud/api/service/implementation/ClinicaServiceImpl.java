package com.dentalcloud.api.service.implementation;

import static com.dentalcloud.api.exception.ApiException.*;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.exception.ApiException;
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
public class ClinicaServiceImpl implements ClinicaService {
  private final DentalRepository db;
  private final ConfiguracionClinicaRepository config;
  private final HorariosAtencionRepository horarios;
  private final ModelMapper mapper;

  @Override
  public Object settings() {
    db.audit();
    return mapper.map(config.findById(1).orElseThrow(ApiException::missing));
  }

  @Override
  public Object update(ClinicaRequestDto request) {
    db.audit();
    Row b = db.body(request);
    return db.update("configuracion_clinica", 1, b);
  }

  @Override
  public Object schedule() {
    db.audit();
    return Map.of(
        "horarios",
        mapper.list(horarios.findAllByOrderByDia()).stream()
            .map(x -> x.only("dia apertura cierre"))
            .toList());
  }

  @Override
  public Object saveSchedule(AgendaRequestDto request) {
    db.audit();
    db.one("select pg_advisory_xact_lock(81194)");
    db.run("delete from horarios_atencion");
    for (var h : request.horarios()) {
      require(h.cierre().isAfter(h.apertura()), "Horario inválido");
      db.insert("horarios_atencion", db.body(h));
    }
    return schedule();
  }
}
