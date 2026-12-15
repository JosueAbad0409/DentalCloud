package com.dentalcloud.api.service;

import com.dentalcloud.api.dto.request.SpecialtyRequestDto;
import java.util.UUID;

public interface SpecialtyService {
  Object list();

  Object save(UUID id, SpecialtyRequestDto input);

  Object archive(UUID id);
}
