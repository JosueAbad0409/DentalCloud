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
public class ConsultaServiceImpl implements ConsultaService {
  private final DentalRepository db;
  private final ClinicalWorkflow flow;

  private Row read(UUID patient, UUID id) {
    var c =
        db.one(
            "select * from consultas where id=? and paciente_id=coalesce(?::uuid,paciente_id) and eliminado_el is null",
            id,
            patient);
    var o = db.first("select * from odontogramas where consulta_id=?", id);
    if (o != null) c.with("odontograma_id", o.id()).with("odontograma", flow.readChart(o));
    var f = db.first("select id from facturas where consulta_id=?", id);
    return c.with(
            "procedimientos",
            db.list("select * from procedimientos_consulta where consulta_id=?", id))
        .with("factura_id", f == null ? null : f.id());
  }

  private void editable(UUID patient, UUID child) {
    var c =
        db.one(
            "select * from consultas where id=? and paciente_id=? and eliminado_el is null for update",
            child,
            patient);
    flow.owner(c.uuid("doctor_id"));
    check(
        db.first("select id from facturas where consulta_id=?", child) == null,
        409,
        "Consulta facturada bloqueada");
  }

  @Override
  public Object create(ConsultaRequestDto request) {
    db.audit();
    Row b = db.body(request);
    return flow.createEntry(request.paciente_id(), b, true, null);
  }

  @Override
  public Object find(UUID id) {
    db.audit();
    return read(null, id);
  }

  @Override
  public Object history(UUID id) {
    db.audit();
    db.patient(id);
    return db.list(
        "select c.*,(select json_agg(l) from procedimientos_consulta l where l.consulta_id=c.id) procedimientos,(select id from facturas where consulta_id=c.id) factura_id,(select id from odontogramas where consulta_id=c.id limit 1) odontograma_id from consultas c where paciente_id=? and eliminado_el is null order by fecha desc",
        id);
  }

  @Override
  public Object addEntry(UUID id, EntradaRequestDto request) {
    db.audit();
    Row b = db.body(request);
    db.patient(id);
    return flow.createEntry(id, b, false, null);
  }

  @Override
  public Object findEntry(UUID id, UUID child) {
    db.audit();
    db.patient(id);
    return read(id, child);
  }

  @Override
  public Object editEntry(UUID id, UUID child, EntradaRequestDto request) {
    db.audit();
    Row b = db.body(request);
    db.patient(id);
    editable(id, child);
    flow.owner(request.doctor_id());
    db.doctor(request.doctor_id());
    var items = b.rows("procedimientos");
    b.remove("procedimientos");
    var c = db.update("consultas", child, b);
    db.run("delete from procedimientos_consulta where consulta_id=?", child);
    return c.with("procedimientos", flow.lines("procedimientos_consulta", child, items));
  }

  @Override
  public Object deleteEntry(UUID id, UUID child) {
    db.audit();
    db.patient(id);
    editable(id, child);
    db.run("update consultas set eliminado_el=now() where id=?", child);
    return Map.of("ok", true);
  }
}
