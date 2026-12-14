package com.dentalcloud.api.service.mapper;

import static com.dentalcloud.api.exception.ApiException.require;

import com.dentalcloud.api.repository.Row;
import java.util.*;

public final class StatusMapper {
  private StatusMapper() {}

  public static final Map<String, String> CITA =
      Map.of(
          "agendada",
          "Agendada",
          "confirmada",
          "Confirmada",
          "en_espera",
          "En Sala de Espera",
          "en_consulta",
          "En Consulta",
          "atendida",
          "Atendida",
          "cancelada",
          "Cancelada",
          "no_asistio",
          "No asistió");
  public static final Map<String, String> FACTURA =
      Map.of(
          "pendiente",
          "Pendiente",
          "parcial",
          "Parcial",
          "cobrada",
          "Cobrado",
          "anulada",
          "Anulada");
  public static final Map<String, String> DIENTE =
      Map.of("obturacion", "resina", "extraccion_indicada", "extraccion");

  public static String input(String s, Map<String, String> labels) {
    if (s == null) return null;
    for (var e : labels.entrySet())
      if (e.getValue().equals(s) || e.getKey().equals(s)) return e.getKey();
    require(
        labels == DIENTE
            && Set.of(
                    "sano",
                    "caries",
                    "sellante",
                    "corona",
                    "implante",
                    "ausente",
                    "endodoncia",
                    "fractura",
                    "puente",
                    "protesis")
                .contains(s),
        "Estado inválido");
    return s;
  }

  public static Object output(Object o) {
    if (o instanceof List<?> l) return l.stream().map(StatusMapper::output).toList();
    if (!(o instanceof Map<?, ?> m)) return o;
    var labels =
        m.containsKey("numero_factura")
            ? FACTURA
            : m.containsKey("inicia_el")
                ? CITA
                : m.containsKey("pieza") || m.containsKey("superficie")
                    ? DIENTE
                    : Map.<String, String>of();
    Row result = new Row();
    m.forEach(
        (k, v) -> {
          String name = k.toString();
          result.put(
              name,
              name.equals("estado") && v instanceof String s
                  ? labels.getOrDefault(s, s)
                  : Set.of("anamnesis", "cambios", "contacto_emergencia").contains(name)
                      ? v
                      : output(v));
        });
    return result;
  }
}
