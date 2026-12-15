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

  public Object users() {
    return db.list(
        """
select u.id,u.nombre,u.email,u.rol,u.doctor_id,u.activo,d.telefono,d.color,d.especialidad_id,e.nombre especialidad
from usuarios u left join doctores d on d.id=u.doctor_id left join especialidades e on e.id=d.especialidad_id
order by u.nombre
""");
  }

  public Object unlinked() {
    return db.list(
        """
        select d.id,d.nombre,d.email,d.telefono,d.color,d.especialidad_id from doctores d
        where not exists(select 1 from usuarios u where u.doctor_id=d.id)
        and (? or not d.ejemplo)
        order by d.nombre
        """,
        db.demo());
  }

  private Row identity(Row input, UUID userId) {
    String email = input.str("email").strip().toLowerCase(Locale.ROOT);
    check(
        db.first(
                "select id from usuarios where email=?::citext and id is distinct from ?::uuid",
                email,
                userId)
            == null,
        409,
        "Este correo ya tiene una cuenta");
    return Row.of("nombre", input.str("nombre").strip(), "email", email);
  }

  private UUID profile(Row input, Row identity, boolean doctor, UUID id, boolean creating) {
    if (!doctor) {
      require(
          id == null && input.only("especialidad_id telefono color").isEmpty(),
          "Solo los odontólogos tienen perfil clínico");
      return null;
    }
    Row previous =
        id == null
            ? new Row()
            : db.one(
                "select especialidad_id,color,telefono from doctores where id=? for update", id);
    if (creating && id != null)
      check(
          db.first("select id from usuarios where doctor_id=?", id) == null,
          409,
          "El perfil ya tiene una cuenta");
    UUID specialty = input.uuid("especialidad_id");
    if (specialty == null && creating) specialty = previous.uuid("especialidad_id");
    require(specialty != null, "Selecciona una especialidad");
    check(
        db.first("select id from especialidades where id=? and activo for share", specialty)
            != null,
        409,
        "La especialidad ya no está disponible");
    Row data =
        new Row(identity)
            .with("especialidad_id", specialty)
            .with("color", input.getOrDefault("color", previous.getOrDefault("color", "#0d9488")))
            .with("telefono", input.getOrDefault("telefono", previous.get("telefono")));
    if (creating) data.with("activo", true).with("ejemplo", false);
    return (id == null ? db.insert("doctores", data) : db.update("doctores", id, data)).id();
  }

  public Object create(UserRequestDto request) {
    db.audit();
    require(
        request.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72,
        "La clave supera los 72 bytes");
    Row input = db.body(request), data = identity(input, null);
    UUID doctor = profile(input, data, "doctor".equals(request.rol()), request.doctor_id(), true);
    data.with("rol", request.rol())
        .with("doctor_id", doctor)
        .with("hash_contrasena", encoder.encode(request.password()));
    return db.insert("usuarios", data).only("id nombre email rol doctor_id activo");
  }

  private Row lock(UUID id) {
    return db.one("select email,doctor_id,rol from usuarios where id=? for update", id);
  }

  public Object update(UUID id, UserEditRequestDto request) {
    db.audit();
    Row old = lock(id), input = db.body(request), data = identity(input, id);
    profile(input, data, "doctor".equals(old.str("rol")), old.uuid("doctor_id"), false);
    if (!old.str("email").equalsIgnoreCase(data.str("email"))) revoke(id);
    return db.update("usuarios", id, data).only("id nombre email rol doctor_id activo");
  }

  public Object status(UUID id, ActiveRequestDto request) {
    db.audit();
    check(!id.equals(SessionUser.current().id()), 409, "No puedes desactivar tu cuenta");
    UUID doctor = lock(id).uuid("doctor_id");
    if (doctor != null) {
      db.one("select id from doctores where id=? for update", doctor);
      if (!request.activo())
        check(
            db.first(
                    "select id from citas where doctor_id=? and estado in"
                        + " ('agendada','confirmada','en_espera','en_consulta') and"
                        + " termina_el>now() limit 1",
                    doctor)
                == null,
            409,
            "Reasigna o cancela las citas pendientes antes de desactivar al odontólogo");
      db.update("doctores", doctor, db.body(request));
    }
    revoke(id);
    return db.update("usuarios", id, db.body(request)).only("id activo");
  }

  private void revoke(UUID id) {
    db.run(
        "update tokens_sesion set revocado_el=now() where usuario_id=? and revocado_el is null",
        id);
    db.run(
        "update recuperacion_contrasenas set usado_el=now() where usuario_id=? and usado_el is"
            + " null",
        id);
  }
}
