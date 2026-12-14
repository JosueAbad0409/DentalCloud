package com.dentalcloud.api.service;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import java.util.*;
import org.springframework.http.*;

public interface ReporteService {
  Object dashboard();

  Object notifications();

  Object production(Map<String, String> query);

  ResponseEntity<?> invoicesCsv(Map<String, String> query);

  ResponseEntity<?> patientsCsv();
}
