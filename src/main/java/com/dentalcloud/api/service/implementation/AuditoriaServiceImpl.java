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
public class AuditoriaServiceImpl implements AuditoriaService {
  private final DentalRepository db;

  @Override
  public Object list(Map<String, String> query) {
    db.audit();
    Row q = new Row(query);
    int limit = q.num("limit", 25), page = q.num("page", 1);
    require(limit > 0 && limit <= 200 && page > 0 && page <= 100000, "Paginación inválida");
    return db.list(
        "select * from registro_auditoria order by creado_el desc,id limit ? offset ?",
        limit,
        (page - 1) * limit);
  }
}
