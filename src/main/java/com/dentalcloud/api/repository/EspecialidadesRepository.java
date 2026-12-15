package com.dentalcloud.api.repository;

import java.util.*;
import org.springframework.stereotype.Repository;

@Repository
@lombok.RequiredArgsConstructor
public class EspecialidadesRepository {
  private final DentalRepository db;

  public List<Row> list() {
    return db.list("select id,nombre from especialidades where activo order by lower(nombre)");
  }

  public Row named(String name) {
    return db.first(
        "select id,activo from especialidades where lower(nombre)=lower(?) for update", name);
  }

  public Row lock(UUID id) {
    return db.one("select id from especialidades where id=? and activo for update", id);
  }

  public boolean assigned(UUID id) {
    return db.first(
            "select id from doctores where especialidad_id=? and (not ejemplo or ?) limit 1",
            id,
            db.demo())
        != null;
  }

  public Row save(UUID id, String name) {
    Row data = Row.of("nombre", name, "activo", true);
    return (id == null ? db.insert("especialidades", data) : db.update("especialidades", id, data))
        .only("id nombre");
  }

  public Row archive(UUID id) {
    return db.update("especialidades", id, Row.of("activo", false)).only("id activo");
  }
}
