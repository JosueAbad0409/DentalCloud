package com.dentalcloud.api.service;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import java.util.*;
import org.springframework.http.*;

public interface TratamientoService {
  Object categories();

  Object list(Map<String, String> query);

  Object create(TratamientoRequestDto request);

  Object update(UUID id, TratamientoRequestDto request);

  Object delete(UUID id);

  Object toggle(UUID id);

  Object codes(Map<String, String> query);
}
