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
public class CitaServiceImpl implements CitaService {
  private final DentalRepository db;

  private void own(UUID id) {
    UUID own = SessionUser.current().doctor_id();
    check(own == null || own.equals(id), 403, "Agenda de otro doctor");
  }

  private Row write(UUID id, Row b) {
    Row old = id == null ? new Row() : db.one("select * from citas where id=? for update", id);
    if (id != null) {
      own(old.uuid("doctor_id"));
      check(!"atendida".equals(old.str("estado")), 409, "Cita atendida");
    }
    if (b.containsKey("estado"))
      b.put("estado", StatusMapper.input(b.str("estado"), StatusMapper.CITA));
    old.putAll(b);
    UUID doctor = old.uuid("doctor_id");
    own(doctor);
    var start = OffsetDateTime.parse(old.str("inicia_el"));
    int duration = old.num("duracion_minutos", 0);
    require(Set.of(15, 30, 45, 60, 90).contains(duration), "Duración inválida");
    var end = start.plusMinutes(duration);
    b.put("termina_el", end);
    if (!"cancelada".equals(old.str("estado"))) {
      db.patient(old.uuid("paciente_id"));
      db.one("select id from doctores where id=? and activo for update", doctor);
      var hit =
          db.first(
              """
select to_char(c.inicia_el,'YYYY-MM-DD HH24:MI') hora,concat_ws(' ',p.nombres,p.apellidos) paciente
from citas c join pacientes p on p.id=c.paciente_id where doctor_id=? and c.id is distinct from ?::uuid
and c.estado<>'cancelada' and tstzrange(inicia_el,termina_el,'[)') && tstzrange(?,?,'[)') limit 1
""",
              doctor,
              id,
              start,
              end);
      if (hit != null)
        throw new ApiException(
            409, "Horario ocupado " + hit.str("hora") + " por " + hit.str("paciente"));
    }
    return id == null ? db.insert("citas", b) : db.update("citas", id, b);
  }

  @Override
  public Object list(Map<String, String> query) {
    db.audit();
    Row q = new Row(query);
    UUID doctor = SessionUser.current().doctor_id();
    if (doctor == null) doctor = q.uuid("doctor_id");
    String state = StatusMapper.input(q.str("estado"), StatusMapper.CITA);
    return db.list(
        """
select c.*,concat_ws(' ',p.nombres,p.apellidos) paciente,d.nombre doctor from citas c join pacientes p on p.id=c.paciente_id join doctores d on d.id=c.doctor_id
where c.inicia_el>=coalesce(?::date,'-infinity') and c.inicia_el<coalesce(?::date+1,'infinity') and c.doctor_id=coalesce(?::uuid,c.doctor_id) and c.estado=coalesce(?::estado_cita,c.estado) order by c.inicia_el
""",
        query.getOrDefault("date", q.str("from")),
        query.getOrDefault("date", q.str("to")),
        doctor,
        state);
  }

  @Override
  public Object create(CitaRequestDto request) {
    db.audit();
    Row b = db.body(request);
    return write(null, b);
  }

  @Override
  public Object update(UUID id, CitaRequestDto request) {
    db.audit();
    Row b = db.body(request);
    return write(id, b);
  }

  @Override
  public Object cancel(UUID id) {
    db.audit();
    return write(id, Row.of("estado", "cancelada"));
  }

  @Override
  public Object status(UUID id, EstadoCitaRequestDto request) {
    db.audit();
    Row b = db.body(request);
    return write(id, b);
  }
}
