package com.dentalcloud.api.service;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import java.util.*;
import org.springframework.http.*;

public interface OdontogramaService {
  Object history(UUID id);

  Object create(UUID id, OdontogramaRequestDto request);
}
