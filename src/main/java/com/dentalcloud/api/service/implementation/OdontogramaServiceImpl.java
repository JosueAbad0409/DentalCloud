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
public class OdontogramaServiceImpl implements OdontogramaService {
  private final DentalRepository db;
  private final ClinicalWorkflow flow;

  @Override
  public Object history(UUID id) {
    db.audit();
    db.patient(id);
    return db
        .list("select * from odontogramas where paciente_id=? order by version desc", id)
        .stream()
        .map(flow::readChart)
        .toList();
  }

  @Override
  public Object create(UUID id, OdontogramaRequestDto request) {
    db.audit();
    Row b = db.body(request);
    db.patient(id);
    return flow.chart(id, b, null);
  }
}
