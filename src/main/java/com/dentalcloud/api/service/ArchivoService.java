package com.dentalcloud.api.service;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.web.multipart.MultipartFile;

public interface ArchivoService {
  Object list(UUID id, Map<String, String> query);

  Object upload(UUID id, Map<String, String> query, List<MultipartFile> files);

  ResponseEntity<?> preview(UUID id);

  ResponseEntity<?> download(UUID id);

  Object edit(UUID id, ArchivoRequestDto request);

  Object delete(UUID id);
}
