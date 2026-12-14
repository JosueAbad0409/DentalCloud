package com.dentalcloud.api.service;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import java.util.*;
import org.springframework.http.*;

public interface ConsultaService {
  Object create(ConsultaRequestDto request);

  Object find(UUID id);

  Object history(UUID id);

  Object addEntry(UUID id, EntradaRequestDto request);

  Object findEntry(UUID id, UUID child);

  Object editEntry(UUID id, UUID child, EntradaRequestDto request);

  Object deleteEntry(UUID id, UUID child);
}
