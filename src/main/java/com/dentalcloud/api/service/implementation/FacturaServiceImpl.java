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
public class FacturaServiceImpl implements FacturaService {
  private final DentalRepository db;
  private final ClinicalWorkflow flow;
  private final FacturasRepository invoices;
  private final DetallesFacturaRepository details;
  private final PagosRepository payments;
  private final ModelMapper mapper;

  @Override
  public Object list(Map<String, String> query) {
    db.audit();
    Row q = new Row(query);
    return db.list(
        """
select f.*,concat_ws(' ',p.nombres,p.apellidos) paciente from facturas f join pacientes p on p.id=f.paciente_id
where f.fecha>=coalesce(?::date,'-infinity') and f.fecha<coalesce(?::date+1,'infinity')
and f.paciente_id=coalesce(?::uuid,f.paciente_id) and f.estado=coalesce(?::estado_factura,f.estado)
and (?::text is null or exists(select 1 from pagos g where g.factura_id=f.id and g.metodo=?::metodo_pago)) order by f.fecha desc
""",
        query.getOrDefault("date", q.str("from")),
        query.getOrDefault("date", q.str("to")),
        q.uuid("paciente_id"),
        StatusMapper.input(q.str("estado"), StatusMapper.FACTURA),
        q.str("metodo"),
        q.str("metodo"));
  }

  @Override
  public Object create(FacturaRequestDto request) {
    db.audit();
    Row b = db.body(request);
    return flow.bill(b, null, null);
  }

  @Override
  public Object find(UUID id) {
    db.audit();
    return mapper
        .map(invoices.findById(id).orElseThrow(ApiException::missing))
        .with("detalles", mapper.list(details.findByFacturaId(id)))
        .with("pagos", mapper.list(payments.findByFacturaIdOrderByFecha(id)));
  }

  @Override
  public Object pay(UUID id, PagoRequestDto request) {
    db.audit();
    Row b = db.body(request);
    return flow.pay(id, b, null);
  }

  @Override
  public Object cancel(UUID id, AnulacionRequestDto request) {
    db.audit();
    Row b = db.body(request);
    var f = db.one("select estado from facturas where id=? for update", id);
    check(!"anulada".equals(f.str("estado")), 409, "Factura ya anulada");
    return db.update(
        "facturas", id, b.with("estado", "anulada").with("anulada_el", OffsetDateTime.now()));
  }

  @Override
  public Object cash(Map<String, String> query) {
    db.audit();
    Row q = new Row(query);
    return db.one(
        """
with dia as(select coalesce(?::date,current_date) d)
select coalesce(sum(monto) filter(where metodo='efectivo'),0) efectivo,
coalesce(sum(monto) filter(where metodo='transferencia'),0) transferencia,coalesce(sum(monto) filter(where metodo='tarjeta'),0) tarjeta,
coalesce(sum(monto),0) cobrado,(select coalesce(sum(saldo),0) from facturas,dia where fecha>=d and fecha<d+1 and estado<>'anulada') por_cobrar
from pagos g join facturas f on g.factura_id=f.id cross join dia where g.fecha>=d and g.fecha<d+1 and f.estado<>'anulada'
""",
        q.str("date"));
  }
}
