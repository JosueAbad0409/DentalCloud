package com.dentalcloud.api.service;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import java.util.*;
import org.springframework.http.*;

public interface ConsentimientoService {
  Object list(UUID id);

  Object create(UUID id, ConsentimientoRequestDto request);

  Object templates();

  Object addTemplate(PlantillaRequestDto request);

  Object template(UUID id);

  Object editTemplate(UUID id, PlantillaRequestDto request);

  Object deleteTemplate(UUID id);
}
