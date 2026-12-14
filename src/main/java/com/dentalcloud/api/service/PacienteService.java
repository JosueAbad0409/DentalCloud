package com.dentalcloud.api.service;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import java.util.*;
import org.springframework.http.*;

public interface PacienteService {
  Object list(Map<String, String> query);

  Object create(PacienteRequestDto request);

  Object find(UUID id);

  Object update(UUID id, PacienteRequestDto request);

  Object delete(UUID id);
}
