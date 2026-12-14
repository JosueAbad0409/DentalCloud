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
public class ReporteServiceImpl implements ReporteService {
  private final DentalRepository db;
  private final FacturaService billing;
  private final CitaService calendar;

  private String field(Object value) {
    String s = Objects.toString(value, "");
    if (s.stripLeading().matches("(?s)^[=+@-].*")) s = "'" + s;
    return "\"" + s.replace("\"", "\"\"") + "\"";
  }

  private ResponseEntity<?> csv(String name, String keys, List<?> rows) {
    var columns = Arrays.asList(keys.split(" "));
    StringBuilder text =
        new StringBuilder("\ufeff").append(String.join(",", columns)).append("\r\n");
    for (Object data : rows) {
      Map<?, ?> row = (Map<?, ?>) data;
      text.append(
              columns.stream()
                  .map(k -> field(row.get(k)))
                  .collect(java.util.stream.Collectors.joining(",")))
          .append("\r\n");
    }
    return ResponseEntity.ok()
        .header("Content-Disposition", "attachment; filename=" + name + ".csv")
        .contentType(MediaType.parseMediaType("text/csv;charset=UTF-8"))
        .body(text.toString());
  }

  @Override
  public Object dashboard() {
    db.audit();
    var user = SessionUser.current();
    var doctor = user.doctor_id();
    var data =
        Row.of(
            "citasHoy",
            calendar.list(
                Map.of("date", LocalDate.now(ZoneId.of("America/Guayaquil")).toString())));
    data.put(
        "cumpleanos",
        db.list(
            "select p.id,nombres,apellidos,d::date fecha from pacientes p join generate_series(current_date-4,current_date+4,interval '1 day') d on to_char(fecha_nacimiento,'MMDD')=to_char(d,'MMDD') where eliminado_el is null order by d"));
    var kpis =
        db.list(
            """
with periodos as(select unidad,date_trunc(unidad,now()) inicio from unnest(array['day','week','month','year']) unidad)
select unidad,(select count(*) from citas where inicia_el>=inicio and inicia_el<inicio+('1 '||unidad)::interval and estado<>'cancelada' and doctor_id=coalesce(?::uuid,doctor_id)) citas,
(select count(*) from pacientes where creado_el>=inicio and eliminado_el is null) pacientes,
(select count(*) from consultas where fecha between inicio and now() and eliminado_el is null and doctor_id=coalesce(?::uuid,doctor_id)) consultas,
(select coalesce(sum(monto),0) from pagos g join facturas f on f.id=g.factura_id where g.fecha between inicio and now() and f.estado<>'anulada') ingresos from periodos
""",
            doctor,
            doctor);
    if (doctor != null) kpis.forEach(r -> r.remove("ingresos"));
    data.put("kpis", kpis);
    if (!"recepcion".equals(user.rol()))
      data.put(
          "topTratamientos",
          db.list(
              "select p.descripcion,sum(p.cantidad) cantidad from procedimientos_consulta p join consultas c on c.id=p.consulta_id where c.eliminado_el is null and doctor_id=coalesce(?::uuid,doctor_id) group by p.descripcion order by cantidad desc limit 10",
              doctor));
    if (doctor == null) {
      data.put(
          "ingresos",
          db.list(
              "select to_char(m,'YYYY-MM') mes,(select coalesce(sum(monto),0) from pagos g join facturas f on f.id=g.factura_id where f.estado<>'anulada' and g.fecha>=m and g.fecha<m+interval '1 month') total from generate_series(date_trunc('month',now())-interval '5 months',date_trunc('month',now()),interval '1 month') m"));
      data.put(
          "saldo",
          db.one("select coalesce(sum(saldo),0) saldo from saldos_pacientes").get("saldo"));
    }
    return data;
  }

  @Override
  public Object notifications() {
    db.audit();
    var doctor = SessionUser.current().doctor_id();
    var out =
        Row.of(
            "citas",
            db.list(
                "select id,paciente_id,inicia_el,estado from citas where estado='agendada' and inicia_el>=now() and doctor_id=coalesce(?::uuid,doctor_id) order by inicia_el",
                doctor));
    if (doctor == null)
      out.put(
          "facturas",
          db.list(
              "select id,paciente_id,numero_factura,saldo from facturas where estado<>'anulada' and saldo>0"));
    return out;
  }

  @Override
  public Object production(Map<String, String> query) {
    db.audit();
    Row q = new Row(query);
    return db.list(
        """
select d.id doctor_id,d.nombre,count(distinct c.id) consultas,coalesce(sum(p.cantidad),0) procedimientos,coalesce(sum(p.total_linea),0) produccion
from consultas c join doctores d on d.id=c.doctor_id left join procedimientos_consulta p on p.consulta_id=c.id
where c.eliminado_el is null and c.fecha>=coalesce(?::date,'-infinity') and c.fecha<coalesce(?::date+1,'infinity') group by d.id order by produccion desc
""",
        query.getOrDefault("from", q.str("date")),
        query.getOrDefault("to", q.str("date")));
  }

  @Override
  public ResponseEntity<?> invoicesCsv(Map<String, String> query) {
    db.audit();
    Row q = new Row(query);
    return csv(
        "facturas",
        "numero_factura fecha paciente subtotal impuesto total monto_pagado saldo estado",
        (List<?>) billing.list(query));
  }

  @Override
  public ResponseEntity<?> patientsCsv() {
    db.audit();
    return csv(
        "pacientes",
        "numero_expediente nombres apellidos numero_identificacion telefono email estado",
        db.list(
            "select numero_expediente,nombres,apellidos,numero_identificacion,telefono,email,estado from pacientes where eliminado_el is null order by numero_expediente"));
  }
}
