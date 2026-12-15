package com.dentalcloud.api.repository;

import com.dentalcloud.api.dto.response.SessionUser;
import com.dentalcloud.api.exception.ApiException;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.web.context.request.*;
import tools.jackson.databind.ObjectMapper;

@Repository
@lombok.RequiredArgsConstructor
public class DentalRepository {
  private final JdbcTemplate jdbc;
  private final org.springframework.core.env.Environment environment;

  public boolean demo() {
    return environment.getProperty("SEED_DEMO", Boolean.class, false);
  }

  private final ObjectMapper mapper;

  public void audit() {
    var user = SessionUser.current();
    var attrs = RequestContextHolder.getRequestAttributes();
    var ip = attrs instanceof ServletRequestAttributes a ? a.getRequest().getRemoteAddr() : "";
    jdbc.queryForMap(
        "select set_config('app.uid',?,true) uid,set_config('app.ip',?,true) ip",
        user == null ? "" : user.id().toString(),
        ip);
  }

  public Row body(Object dto) {
    var r = mapper.convertValue(dto, Row.class);
    r.values().removeIf(Objects::isNull);
    return r;
  }

  public List<Row> list(String sql, Object... args) {
    return jdbc.query(
        sql,
        (rs, n) -> {
          var row = new Row();
          var md = rs.getMetaData();
          for (int i = 1; i <= md.getColumnCount(); i++) {
            String name = md.getColumnLabel(i), type = md.getColumnTypeName(i);
            Object value =
                switch (type) {
                  case "json", "jsonb" ->
                      rs.getString(i) == null
                          ? null
                          : mapper.readValue(rs.getString(i), Object.class);
                  case "timestamptz" -> rs.getObject(i, java.time.OffsetDateTime.class);
                  case "date",
                      "time",
                      "inet",
                      "citext",
                      "estado_cita",
                      "estado_dental",
                      "estado_factura",
                      "rol_usuario",
                      "metodo_pago" ->
                      rs.getString(i);
                  default -> rs.getObject(i);
                };
            row.put(name, value);
          }
          return row;
        },
        args);
  }

  public Row first(String sql, Object... args) {
    var rows = list(sql, args);
    return rows.isEmpty() ? null : rows.getFirst();
  }

  public Row one(String sql, Object... args) {
    var v = first(sql, args);
    if (v == null) throw ApiException.missing();
    return v;
  }

  public int run(String sql, Object... args) {
    return jdbc.update(sql, args);
  }

  // El nombre de tabla proviene exclusivamente de los servicios. Los campos provienen de DTO
  // tipados.
  private String fields(String table, Row data) {
    if (data.isEmpty()
        || !table.matches("[a-z_]+")
        || data.keySet().stream().anyMatch(k -> !k.matches("[a-z_][a-z_0-9]*")))
      throw new ApiException(400, "Campos inválidos");
    return String.join(",", data.keySet());
  }

  public Row insert(String table, Row data) {
    String cols = fields(table, data);
    return one(
        "insert into "
            + table
            + " ("
            + cols
            + ") select "
            + cols
            + " from jsonb_populate_record(null::"
            + table
            + ",?::jsonb) returning *",
        mapper.writeValueAsString(data));
  }

  public Row update(String table, Object id, Row data) {
    String cols = fields(table, data);
    return one(
        "update "
            + table
            + " set ("
            + cols
            + ")=(select "
            + cols
            + " from jsonb_populate_record(null::"
            + table
            + ",?::jsonb)) where id=? returning *",
        mapper.writeValueAsString(data),
        id);
  }

  public void patient(UUID id) {
    one("select id from pacientes where id=? and eliminado_el is null for update", id);
  }

  public void doctor(UUID id) {
    ApiException.check(
        first(
                "select d.id from doctores d left join usuarios u on u.doctor_id=d.id where d.id=?"
                    + " and d.activo and coalesce(u.activo,?) for update of d",
                id,
                demo())
            != null,
        409,
        "Selecciona un odontólogo con cuenta activa");
  }
}
