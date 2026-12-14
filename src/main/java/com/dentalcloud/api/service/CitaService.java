package com.dentalcloud.api.service;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import java.util.*;
import org.springframework.http.*;

public interface CitaService {
  Object list(Map<String, String> query);

  Object create(CitaRequestDto request);

  Object update(UUID id, CitaRequestDto request);

  Object cancel(UUID id);

  Object status(UUID id, EstadoCitaRequestDto request);
}
