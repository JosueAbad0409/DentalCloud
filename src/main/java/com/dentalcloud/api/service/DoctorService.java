package com.dentalcloud.api.service;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import java.util.*;
import org.springframework.http.*;

public interface DoctorService {
  Object list();

  Object create(DoctorRequestDto request);

  Object update(UUID id, DoctorRequestDto request);

  Object delete(UUID id);
}
