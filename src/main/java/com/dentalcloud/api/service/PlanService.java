package com.dentalcloud.api.service;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import java.util.*;
import org.springframework.http.*;

public interface PlanService {
  Object list(UUID id);

  Object create(UUID id, PlanRequestDto request);

  Object find(UUID id, UUID child);

  Object update(UUID id, UUID child, PlanRequestDto request);

  Object delete(UUID id, UUID child);

  Object approve(UUID id, UUID child);
}
