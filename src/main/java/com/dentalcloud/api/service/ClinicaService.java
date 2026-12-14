package com.dentalcloud.api.service;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import java.util.*;
import org.springframework.http.*;

public interface ClinicaService {
  Object settings();

  Object update(ClinicaRequestDto request);

  Object schedule();

  Object saveSchedule(AgendaRequestDto request);
}
