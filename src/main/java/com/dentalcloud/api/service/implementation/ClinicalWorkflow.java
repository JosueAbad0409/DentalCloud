package com.dentalcloud.api.service.implementation;

import static com.dentalcloud.api.exception.ApiException.*;

import com.dentalcloud.api.dto.response.SessionUser;
import com.dentalcloud.api.repository.*;
import com.dentalcloud.api.service.mapper.StatusMapper;
import java.math.*;
import java.time.*;
import java.util.*;
import tools.jackson.databind.ObjectMapper;

@org.springframework.stereotype.Service
@org.springframework.transaction.annotation.Transactional
@lombok.RequiredArgsConstructor
public class ClinicalWorkflow {
  private final DentalRepository db;
  private final ObjectMapper json;
  private static final List<String> SURFACES =
      List.of("vestibular", "lingual", "mesial", "distal", "oclusal");

  public void owner(UUID doctor) {
    var u = SessionUser.current();
    check(
        u == null || u.doctor_id() == null || doctor.equals(u.doctor_id()),
        403,
        "Doctor no autorizado");
  }

  public Row chart(UUID patient, Row b, UUID consultation) {
    db.patient(patient);
    boolean adult = "adulto".equals(b.str("denticion"));
    var teeth = new LinkedHashMap<Integer, Row>();
    for (int q : adult ? new int[] {1, 2, 4, 3} : new int[] {5, 6, 8, 7}) {
      for (int n = 1; n <= (adult ? 8 : 5); n++) {
        int piece = q * 10 + n;
        teeth.put(piece, Row.of("pieza", piece, "estado", "sano", "superficies", List.of()));
      }
    }
    Set<Integer> seen = new HashSet<>();
    for (Row t : b.rows("dientes")) {
      int n = t.num("pieza", 0);
      require(teeth.containsKey(n) && seen.add(n), "Pieza FDI inválida o repetida");
      t.values().removeIf(Objects::isNull);
      t.put(
          "estado",
          StatusMapper.input(Objects.toString(t.get("estado"), "sano"), StatusMapper.DIENTE));
      var faces = t.rows("superficies");
      require(
          faces.stream().map(s -> s.str("superficie")).distinct().count() == faces.size(),
          "Superficie repetida");
      for (var s : faces) s.put("estado", StatusMapper.input(s.str("estado"), StatusMapper.DIENTE));
      t.put("superficies", faces);
      teeth.put(n, t);
    }
    var o =
        db.one(
            """
 insert into odontogramas(paciente_id,consulta_id,denticion,observaciones,version)
 select ?,?,?,?,coalesce(max(version),0)+1 from odontogramas where paciente_id=? returning *
 """,
            patient,
            consultation,
            b.str("denticion"),
            b.str("observaciones"),
            patient);
    db.run(
        """
 with datos as(select * from jsonb_to_recordset(?::jsonb) as x(pieza int,estado estado_dental,notas text,superficies jsonb)),
 nuevos as(insert into odontograma_dientes(odontograma_id,pieza,estado,notas) select ?,pieza,estado,notas from datos returning id,pieza)
 insert into odontograma_superficies(diente_id,superficie,estado)
 select n.id,f.nombre,coalesce(s.estado,'sano') from nuevos n join datos d using(pieza)
 cross join unnest(?::text[]) f(nombre)
 left join lateral jsonb_to_recordset(d.superficies) as s(superficie text,estado estado_dental) on s.superficie=f.nombre
 """,
        json.writeValueAsString(teeth.values()),
        o.id(),
        "{" + String.join(",", SURFACES) + "}");
    return readChart(o);
  }

  public Row readChart(Row o) {
    var teeth =
        db.list(
            """
 select d.*,(select jsonb_agg(jsonb_build_object('superficie',s.superficie,'estado',s.estado) order by s.superficie)
 from odontograma_superficies s where s.diente_id=d.id) superficies
 from odontograma_dientes d where odontograma_id=? order by
 case when pieza/10 in (1,5) then 1 when pieza/10 in (2,6) then 2 when pieza/10 in (4,8) then 3 else 4 end,
 case when pieza/10 in (1,4,5,8) then -pieza else pieza end
 """,
            o.id());
    var counts = new Row();
    Map.of(
            "caries",
            Set.of("caries"),
            "restauraciones",
            Set.of("obturacion", "sellante"),
            "protesisImplantes",
            Set.of("corona", "implante"),
            "ausentesExodoncia",
            Set.of("ausente", "extraccion_indicada"))
        .forEach(
            (k, states) ->
                counts.put(
                    k,
                    teeth.stream()
                        .filter(
                            t ->
                                states.contains(t.str("estado"))
                                    || t.rows("superficies").stream()
                                        .anyMatch(s -> states.contains(s.str("estado"))))
                        .count()));
    return o.with("dientes", teeth).with("summaryCounters", counts);
  }

  public List<Row> lines(String table, UUID id, List<Row> data) {
    String fk =
        switch (table) {
          case "procedimientos_consulta" -> "consulta_id";
          case "detalles_factura" -> "factura_id";
          case "items_plan" -> "plan_id";
          default -> throw new IllegalArgumentException();
        };
    for (var l : data) {
      int count = l.num("cantidad", 1);
      require(count > 0 && count <= 1000, "Cantidad inválida");
      require(
          l.get("pieza") == null || l.str("pieza").matches("[1-4][1-8]|[5-8][1-5]"),
          "Pieza inválida");
      require(
          l.uuid("tratamiento_id") != null || !Objects.toString(l.get("descripcion"), "").isBlank(),
          "Falta tratamiento o descripción");
    }
    var result =
        db.list(
            "insert into "
                + table
                + " ("
                + fk
                + ",tratamiento_id,descripcion,pieza,cantidad,precio_unitario,porcentaje_descuento) "
                + """
 select ?,l.tratamiento_id,coalesce(nullif(trim(l.descripcion),''),t.nombre),l.pieza,coalesce(l.cantidad,1),l.precio_unitario,coalesce(l.porcentaje_descuento,0)
 from jsonb_to_recordset(?::jsonb) l(tratamiento_id uuid,descripcion text,pieza int,cantidad int,precio_unitario numeric,porcentaje_descuento numeric)
 left join tratamientos t on t.id=l.tratamiento_id and t.activo and t.eliminado_el is null
 where l.tratamiento_id is null or t.id is not null returning *
 """,
            id,
            json.writeValueAsString(data));
    require(result.size() == data.size(), "Tratamiento no disponible");
    return result;
  }

  public Row createEntry(UUID patient, Row b, boolean complete, OffsetDateTime demoDate) {
    db.patient(patient);
    var doctor = b.uuid("doctor_id");
    owner(doctor);
    db.doctor(doctor);
    UUID appointment = b.uuid("cita_id");
    if (appointment != null) {
      var a = db.one("select * from citas where id=? for update", appointment);
      check(
          patient.equals(a.uuid("paciente_id"))
              && doctor.equals(a.uuid("doctor_id"))
              && !Set.of("atendida", "cancelada", "no_asistio").contains(a.str("estado")),
          409,
          "La cita no coincide o está cerrada");
    }
    var c =
        db.insert(
            "consultas",
            b.only("doctor_id fecha motivo diagnostico cie10 notas receta cita_id")
                .with("paciente_id", patient));
    c.put("procedimientos", lines("procedimientos_consulta", c.id(), b.rows("procedimientos")));
    if (b.get("odontograma") != null)
      c.put("odontograma", chart(patient, b.nested("odontograma"), c.id()));
    if (appointment != null) db.run("update citas set estado='atendida' where id=?", appointment);
    if (complete) c.put("factura", bill(b, c.id(), demoDate));
    return c;
  }

  public Row bill(Row b, UUID consultation, OffsetDateTime demoDate) {
    UUID patient = b.uuid("paciente_id");
    db.patient(patient);
    var f =
        db.one(
            """
 insert into facturas(paciente_id,consulta_id,fecha,subtotal,porcentaje_impuesto,impuesto,total)
 select ?,?,coalesce(?::timestamptz,now()),0,porcentaje_impuesto,0,0 from configuracion_clinica where id=1 returning *
 """,
            patient,
            consultation,
            demoDate);
    var details =
        lines(
            "detalles_factura",
            f.id(),
            b.rows(consultation == null ? "detalles" : "procedimientos"));
    f =
        db.one(
            """
 with base as(select sum(total_linea) sub from detalles_factura where factura_id=?)
 update facturas f set subtotal=sub,impuesto=round(sub*porcentaje_impuesto/100,2),total=sub+round(sub*porcentaje_impuesto/100,2),
 estado=(case when sub=0 then 'cobrada' else 'pendiente' end)::estado_factura from base where f.id=? returning f.*
 """,
            f.id(),
            f.id());
    List<Object> pagos = new ArrayList<>();
    if (b.amount("monto_pagado").signum() > 0) {
      var paid =
          pay(
              f.id(),
              b.only("metodo referencia cuotas").with("monto", b.amount("monto_pagado")),
              demoDate);
      f = paid.nested("factura");
      pagos.add(paid.get("pago"));
    }
    return f.with("detalles", details).with("pagos", pagos);
  }

  public Row pay(UUID invoice, Row b, OffsetDateTime demoDate) {
    var f = db.one("select * from facturas where id=? for update", invoice);
    check(!"anulada".equals(f.str("estado")), 409, "Factura anulada");
    BigDecimal amount = b.amount("monto");
    require(
        amount.signum() > 0 && amount.compareTo(f.amount("saldo")) <= 0,
        "Monto fuera del saldo pendiente");
    int months = b.num("cuotas", 1);
    require(
        b.get("metodo") != null
            && Set.of(1, 3, 6, 12).contains(months)
            && (months == 1 || "tarjeta".equals(b.str("metodo"))),
        "Método o cuotas inválidos");
    if (demoDate != null) b.put("fecha", demoDate);
    var payment = db.insert("pagos", b.with("factura_id", invoice));
    var updated =
        db.one(
            "update facturas set monto_pagado=monto_pagado+?,estado=(case when saldo=? then 'cobrada' else 'parcial' end)::estado_factura where id=? returning *",
            amount,
            amount,
            invoice);
    return Row.of("factura", updated, "pago", payment);
  }
}
