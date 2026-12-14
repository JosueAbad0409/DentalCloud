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
public class PacienteServiceImpl implements PacienteService {
  private final DentalRepository db;
  private final PacientesRepository pacientes;
  private final ModelMapper mapper;

  private boolean desk() {
    return "recepcion".equals(SessionUser.current().rol());
  }

  private Row safe(Row p) {
    if (desk()) p.remove("anamnesis");
    return p;
  }

  private Row write(UUID id, Row b) {
    check(!desk() || !b.containsKey("anamnesis"), 403, "Datos clínicos restringidos");
    var doc = b.str("numero_identificacion");
    if ("cedula".equals(b.str("tipo_identificacion")))
      require(Ecuador.cedula(doc), "Cédula inválida");
    if ("ruc".equals(b.str("tipo_identificacion")))
      require(doc.matches("[0-9]{10}001"), "RUC inválido");
    if (id == null) return safe(db.insert("pacientes", b));
    db.patient(id);
    return safe(db.update("pacientes", id, b));
  }

  @Override
  public Object list(Map<String, String> query) {
    db.audit();
    Row q = new Row(query);
    int page = q.num("page", 1), limit = q.num("limit", 25);
    require(page > 0 && page <= 100000 && limit > 0 && limit <= 200, "Paginación inválida");
    String term = "%" + query.getOrDefault("q", "") + "%",
        state = query.getOrDefault("estado", "%");
    String where =
        " from pacientes p join saldos_pacientes s on p.id=s.paciente_id where eliminado_el is null and estado like ? and concat_ws(' ',nombres,apellidos,numero_expediente,numero_identificacion,telefono) ilike ?";
    return Row.of(
        "total",
        db.one("select count(*) n" + where, state, term).get("n"),
        "page",
        page,
        "limit",
        limit,
        "data",
        db.list(
            "select p.id,nombres,apellidos,numero_expediente,numero_identificacion,fecha_nacimiento,telefono,email,estado,saldo"
                + where
                + " order by apellidos,nombres,p.id limit ? offset ?",
            state,
            term,
            limit,
            (page - 1) * limit));
  }

  @Override
  public Object create(PacienteRequestDto request) {
    db.audit();
    Row b = db.body(request);
    return write(null, b);
  }

  @Override
  public Object find(UUID id) {
    db.audit();
    return safe(mapper.map(
            pacientes.findByIdAndEliminadoElIsNull(id).orElseThrow(ApiException::missing)))
        .with(
            "saldo",
            db.one("select saldo from saldos_pacientes where paciente_id=?", id).get("saldo"));
  }

  @Override
  public Object update(UUID id, PacienteRequestDto request) {
    db.audit();
    Row b = db.body(request);
    return write(id, b);
  }

  @Override
  public Object delete(UUID id) {
    db.audit();
    db.patient(id);
    check(
        db.first(
                "select id from citas where paciente_id=? and inicia_el>=now() and estado not in ('atendida','cancelada')",
                id)
            == null,
        409,
        "Cancele las citas pendientes");
    db.run("update pacientes set eliminado_el=now() where id=?", id);
    return Map.of("ok", true);
  }
}
