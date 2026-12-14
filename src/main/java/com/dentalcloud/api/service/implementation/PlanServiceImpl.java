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
public class PlanServiceImpl implements PlanService {
  private final DentalRepository db;
  private final ClinicalWorkflow flow;

  private void pending(UUID id, UUID child) {
    check(
        "pendiente"
            .equals(
                db.one(
                        "select estado from planes_tratamiento where id=? and paciente_id=? for update",
                        child,
                        id)
                    .str("estado")),
        409,
        "Plan ya aprobado");
  }

  @Override
  public Object list(UUID id) {
    db.audit();
    db.patient(id);
    return db.list(
        "select p.*,(select json_agg(i) from items_plan i where i.plan_id=p.id) items from planes_tratamiento p where paciente_id=? order by creado_el desc",
        id);
  }

  @Override
  public Object create(UUID id, PlanRequestDto request) {
    db.audit();
    Row b = db.body(request);
    db.patient(id);
    var p = db.insert("planes_tratamiento", b.only("nombre notas").with("paciente_id", id));
    return p.with("items", flow.lines("items_plan", p.id(), b.rows("items")));
  }

  @Override
  public Object find(UUID id, UUID child) {
    db.audit();
    db.patient(id);
    return db.one("select * from planes_tratamiento where id=? and paciente_id=?", child, id)
        .with("items", db.list("select * from items_plan where plan_id=?", child));
  }

  @Override
  public Object update(UUID id, UUID child, PlanRequestDto request) {
    db.audit();
    Row b = db.body(request);
    db.patient(id);
    pending(id, child);
    db.run("delete from items_plan where plan_id=?", child);
    return db.update("planes_tratamiento", child, b.only("nombre notas"))
        .with("items", flow.lines("items_plan", child, b.rows("items")));
  }

  @Override
  public Object delete(UUID id, UUID child) {
    db.audit();
    db.patient(id);
    pending(id, child);
    db.run("delete from planes_tratamiento where id=?", child);
    return Map.of("ok", true);
  }

  @Override
  public Object approve(UUID id, UUID child) {
    db.audit();
    db.patient(id);
    pending(id, child);
    db.run(
        "update items_plan set estado='en_proceso' where plan_id=? and estado='pendiente'", child);
    db.run("update planes_tratamiento set estado='aprobado',aprobado_el=now() where id=?", child);
    return find(id, child);
  }
}
