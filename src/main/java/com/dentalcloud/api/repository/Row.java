package com.dentalcloud.api.repository;

import java.math.BigDecimal;
import java.util.*;

public class Row extends LinkedHashMap<String, Object> {
  public Row() {}

  public Row(Map<String, ?> data) {
    super(data);
  }

  public static Row of(Object... pairs) {
    Row r = new Row();
    for (int i = 0; i < pairs.length; i += 2) r.put((String) pairs[i], pairs[i + 1]);
    return r;
  }

  public Row with(String key, Object value) {
    put(key, value);
    return this;
  }

  public Row only(String names) {
    var row = new Row();
    for (String k : names.split(" ")) if (containsKey(k)) row.put(k, get(k));
    return row;
  }

  public String str(String k) {
    return Objects.toString(get(k), null);
  }

  public UUID id() {
    return uuid("id");
  }

  public UUID uuid(String k) {
    return get(k) == null ? null : UUID.fromString(str(k));
  }

  public int num(String k, int def) {
    return get(k) == null ? def : Integer.parseInt(str(k));
  }

  public BigDecimal amount(String k) {
    return get(k) == null ? BigDecimal.ZERO : new BigDecimal(str(k));
  }

  @SuppressWarnings("unchecked")
  public List<Row> rows(String k) {
    return ((List<Map<String, Object>>) getOrDefault(k, List.of())).stream().map(Row::new).toList();
  }

  @SuppressWarnings("unchecked")
  public Row nested(String k) {
    return new Row((Map<String, Object>) get(k));
  }
}
