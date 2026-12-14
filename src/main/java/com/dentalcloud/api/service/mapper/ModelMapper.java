package com.dentalcloud.api.service.mapper;

import com.dentalcloud.api.repository.Row;
import java.util.*;
import tools.jackson.databind.ObjectMapper;

@org.springframework.stereotype.Component
@lombok.RequiredArgsConstructor
public class ModelMapper {
  private final ObjectMapper mapper;

  public Row map(Object entity) {
    var v = mapper.convertValue(entity, Row.class);
    var result = new Row();
    v.forEach(
        (k, val) ->
            result.put(k.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT), val));
    return result;
  }

  public List<Row> list(List<?> entities) {
    return entities.stream().map(this::map).toList();
  }
}
