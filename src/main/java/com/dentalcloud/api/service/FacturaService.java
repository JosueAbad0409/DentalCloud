package com.dentalcloud.api.service;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import java.util.*;
import org.springframework.http.*;

public interface FacturaService {
  Object list(Map<String, String> query);

  Object create(FacturaRequestDto request);

  Object find(UUID id);

  Object pay(UUID id, PagoRequestDto request);

  Object cancel(UUID id, AnulacionRequestDto request);

  Object cash(Map<String, String> query);
}
