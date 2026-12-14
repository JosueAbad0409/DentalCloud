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

@Service
@lombok.RequiredArgsConstructor
@Transactional
public class UserServiceImpl implements UserService {
  private final DentalRepository db;
  private final org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder encoder;

  @Override
  public Object users() {
    db.audit();
    return db.list("select id,nombre,email,rol,doctor_id,activo from usuarios order by nombre");
  }

  @Override
  public Object create(UserRequestDto request) {
    db.audit();
    Row b = db.body(request);
    require(
        request.rol().equals("doctor") == (request.doctor_id() != null),
        "Asociación de doctor inválida");
    if (request.doctor_id() != null) db.doctor(request.doctor_id());
    require(
        request.password().length() >= 12
            && request.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72,
        "Clave inválida");
    b.remove("password");
    b.put("hash_contrasena", encoder.encode(request.password()));
    return db.insert("usuarios", b).only("id nombre email rol doctor_id activo");
  }

  @Override
  public Object status(UUID id, ActiveRequestDto request) {
    db.audit();
    Row b = db.body(request);
    check(!id.equals(SessionUser.current().id()), 409, "No puedes desactivar tu cuenta");
    var user = db.update("usuarios", id, b);
    db.run(
        "update tokens_sesion set revocado_el=now() where usuario_id=? and revocado_el is null",
        id);
    db.run(
        "update recuperacion_contrasenas set usado_el=now() where usuario_id=? and usado_el is null",
        id);
    return user.only("id activo");
  }
}
