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
public class TratamientoServiceImpl implements TratamientoService {
  private final DentalRepository db;
  private final CategoriasTratamientoRepository categories;
  private final ModelMapper mapper;

  private Row change(UUID id, Row b) {
    db.one("select id from tratamientos where id=? and eliminado_el is null for update", id);
    return db.update("tratamientos", id, b);
  }

  @Override
  public Object categories() {
    db.audit();
    return mapper.list(categories.findAllByOrderByNombre());
  }

  @Override
  public Object list(Map<String, String> query) {
    db.audit();
    Row q = new Row(query);
    return db.list(
        "select * from tratamientos where eliminado_el is null and concat_ws(' ',codigo,nombre) ilike ? and categoria_id=coalesce(?::uuid,categoria_id) order by codigo",
        "%" + query.getOrDefault("q", "") + "%",
        q.uuid("categoria_id"));
  }

  @Override
  public Object create(TratamientoRequestDto request) {
    db.audit();
    Row b = db.body(request);
    return db.insert("tratamientos", b);
  }

  @Override
  public Object update(UUID id, TratamientoRequestDto request) {
    db.audit();
    Row b = db.body(request);
    return change(id, b);
  }

  @Override
  public Object delete(UUID id) {
    db.audit();
    return change(id, Row.of("activo", false, "eliminado_el", OffsetDateTime.now()));
  }

  @Override
  public Object toggle(UUID id) {
    db.audit();
    return db.one(
        "update tratamientos set activo=not activo where id=? and eliminado_el is null returning *",
        id);
  }

  @Override
  public Object codes(Map<String, String> query) {
    db.audit();
    Row q = new Row(query);
    return db.list(
        "select * from codigos_cie10 where concat_ws(' ',codigo,descripcion) ilike ? order by codigo",
        "%" + query.getOrDefault("q", "") + "%");
  }
}
