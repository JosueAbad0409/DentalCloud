package com.dentalcloud.api.service.implementation;

import static com.dentalcloud.api.exception.ApiException.*;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.repository.*;
import com.dentalcloud.api.service.*;
import com.dentalcloud.api.service.mapper.*;
import java.time.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@lombok.RequiredArgsConstructor
@Transactional
public class ArchivoServiceImpl implements ArchivoService {
  private final DentalRepository db;
  private final StorageRepository storage;

  private Row clean(Row f) {
    f.remove("clave");
    return f;
  }

  private ResponseEntity<?> send(UUID id, boolean preview) {
    var f = db.one("select * from archivos_pacientes where id=?", id);
    boolean inline =
        preview
            && Set.of("image/jpeg", "image/png", "image/webp", "application/pdf")
                .contains(f.str("mime"));
    var disposition =
        (inline ? ContentDisposition.inline() : ContentDisposition.attachment())
            .filename(
                f.str("nombre").replaceAll("[\\p{Cntrl}/]", "_"),
                java.nio.charset.StandardCharsets.UTF_8)
            .build();
    return ResponseEntity.ok()
        .header("Content-Disposition", disposition.toString())
        .header("Content-Security-Policy", "default-src 'none'; sandbox")
        .contentLength(f.num("bytes", 0))
        .contentType(
            inline ? MediaType.parseMediaType(f.str("mime")) : MediaType.APPLICATION_OCTET_STREAM)
        .body(storage.open(f.str("clave")));
  }

  @Override
  public Object list(UUID id, Map<String, String> query) {
    db.audit();
    Row q = new Row(query);
    db.patient(id);
    return db
        .list(
            "select * from archivos_pacientes where paciente_id=? and"
                + " categoria=coalesce(?::text,categoria) order by creado_el desc",
            id,
            q.str("categoria"))
        .stream()
        .map(this::clean)
        .toList();
  }

  @Override
  public Object upload(UUID id, Map<String, String> query, List<MultipartFile> files) {
    db.audit();
    Row q = new Row(query);
    db.patient(id);
    require(!files.isEmpty() && files.size() <= 8, "Adjunta de uno a ocho archivos");
    List<Row> out = new ArrayList<>();
    for (var file : files) {
      check(file.getSize() <= 25L * 1024 * 1024, 413, "Máximo 25 MiB");
      String name =
          query.getOrDefault("nombre", Objects.toString(file.getOriginalFilename(), "archivo"));
      String category = query.getOrDefault("categoria", "general");
      require(
          !name.isBlank()
              && name.length() <= 255
              && !category.isBlank()
              && category.length() <= 250
              && query.getOrDefault("descripcion", "").length() <= 12000,
          "Datos de archivo inválidos");
      String key = UUID.randomUUID().toString();
      String hash = storage.store(key, file);
      out.add(
          clean(
              db.insert(
                  "archivos_pacientes",
                  Row.of(
                      "paciente_id",
                      id,
                      "nombre",
                      name,
                      "categoria",
                      category,
                      "descripcion",
                      q.str("descripcion"),
                      "clave",
                      key,
                      "mime",
                      Objects.toString(file.getContentType(), "application/octet-stream"),
                      "bytes",
                      file.getSize(),
                      "checksum_sha256",
                      hash))));
    }
    return out;
  }

  @Override
  public ResponseEntity<?> preview(UUID id) {
    db.audit();
    return send(id, true);
  }

  @Override
  public ResponseEntity<?> download(UUID id) {
    db.audit();
    return send(id, false);
  }

  @Override
  public Object edit(UUID id, ArchivoRequestDto request) {
    db.audit();
    Row b = db.body(request);
    return clean(db.update("archivos_pacientes", id, b));
  }

  @Override
  public Object delete(UUID id) {
    db.audit();
    var file = db.one("delete from archivos_pacientes where id=? returning clave", id);
    storage.deleteOnCommit(file.str("clave"));
    return Map.of("ok", true);
  }
}
