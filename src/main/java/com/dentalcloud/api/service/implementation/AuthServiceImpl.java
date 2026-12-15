package com.dentalcloud.api.service.implementation;

import static com.dentalcloud.api.exception.ApiException.*;

import com.dentalcloud.api.dto.request.*;
import com.dentalcloud.api.dto.response.*;
import com.dentalcloud.api.exception.ApiException;
import com.dentalcloud.api.repository.*;
import com.dentalcloud.api.security.jwt.JwtGenerator;
import com.dentalcloud.api.service.*;
import com.dentalcloud.api.service.mapper.*;
import java.time.*;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@lombok.RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {
  private final DentalRepository db;
  private final JwtGenerator jwt;
  private final org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder encoder;
  private final org.springframework.mail.javamail.JavaMailSender mail;
  private final jakarta.servlet.http.HttpServletRequest http;

  @Value("${SMTP_FROM:no-reply@example.org}")
  private String from;

  private final String fallback =
          new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder(12)
                  .encode(UUID.randomUUID().toString());

  private Row account(String email) {
    return db.first(
            "select *,bloqueado_hasta>now() bloqueado from usuarios where email=?::citext and activo"
                    + " and (doctor_id is null or exists(select 1 from doctores where id=usuarios.doctor_id"
                    + " and activo)) for update",
            email);
  }

  private LoginResponseDto issue(Row user) {
    UUID uid = user.id();
    String raw = jwt.opaque();
    var session =
            db.one(
                    "insert into tokens_sesion(usuario_id,hash_token,agente_usuario,direccion_ip,expira_el)"
                            + " values(?,?,left(?,512),?::inet,now()+interval '30 days') returning id",
                    uid,
                    jwt.digest("refresh", raw),
                    http.getHeader("User-Agent"),
                    http.getRemoteAddr());
    return new LoginResponseDto(
            jwt.token(uid, session.id()), raw, 900, user.only("id nombre email rol doctor_id"));
  }

  private Object password(UUID id, String value) {
    require(
            value.length() >= 12
                    && value.getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72,
            "Clave de 12 caracteres como mínimo y máximo 72 bytes");
    db.run(
            "update usuarios set hash_contrasena=?,intentos_fallidos=0,bloqueado_hasta=null where id=?",
            encoder.encode(value),
            id);
    db.run(
            "update tokens_sesion set revocado_el=now() where usuario_id=? and revocado_el is null",
            id);
    db.run(
            "update recuperacion_contrasenas set usado_el=now() where usuario_id=? and usado_el is"
                    + " null",
            id);
    return Map.of("ok", true);
  }

  @Transactional(noRollbackFor = ApiException.class)
  @Override
  public LoginResponseDto login(LoginRequestDto request) {
    db.audit();
    var u = account(request.email());
    boolean ok =
            request.password().getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72
                    && encoder.matches(request.password(), u == null ? fallback : u.str("hash_contrasena"));
    if (u == null || Boolean.TRUE.equals(u.get("bloqueado")) || !ok) {
      if (u != null && !Boolean.TRUE.equals(u.get("bloqueado")))
        db.run(
                "update usuarios set bloqueado_hasta=case when intentos_fallidos>=4 then now()+interval"
                        + " '15 minutes' end,intentos_fallidos=case when intentos_fallidos>=4 then 0 else"
                        + " intentos_fallidos+1 end where id=?",
                u.id());
      throw new ApiException(401, "Credenciales inválidas o cuenta bloqueada");
    }
    if (u.num("intentos_fallidos", 0) > 0 || u.get("bloqueado_hasta") != null)
      db.run("update usuarios set intentos_fallidos=0,bloqueado_hasta=null where id=?", u.id());
    return issue(u);
  }

  @Override
  public LoginResponseDto refresh(RefreshRequestDto request) {
    db.audit();
    var t =
            db.first(
                    "update tokens_sesion t set revocado_el=now() from usuarios u where u.id=t.usuario_id"
                            + " and u.activo and (u.doctor_id is null or exists(select 1 from doctores where"
                            + " id=u.doctor_id and activo)) and t.hash_token=? and t.expira_el>now() and"
                            + " t.revocado_el is null returning u.id,u.nombre,u.email,u.rol,u.doctor_id",
                    jwt.digest("refresh", request.refreshToken()));
    check(t != null, 401, "Sesión expirada");
    return issue(t);
  }

  @Override
  public Object logout() {
    db.audit();
    db.run("update tokens_sesion set revocado_el=now() where id=?", SessionUser.current().sid());
    return Map.of("ok", true);
  }

  @Override
  public SessionUser me() {
    db.audit();
    return SessionUser.current();
  }

  @Override
  public Object forgot(ForgotRequestDto request) {
    db.audit();
    var u = account(request.email());
    if (u != null
            && db.first(
            "select id from recuperacion_contrasenas where usuario_id=? and"
                    + " creado_el>now()-interval '60 seconds'",
            u.id())
            == null) {
      String code = jwt.code();
      db.run(
              "update recuperacion_contrasenas set usado_el=now() where usuario_id=? and usado_el is"
                      + " null",
              u.id());
      db.run(
              "insert into recuperacion_contrasenas(usuario_id,hash_codigo,expira_el)"
                      + " values(?,?,now()+interval '15 minutes')",
              u.id(),
              jwt.digest("code" + u.id(), code));
      var msg = new org.springframework.mail.SimpleMailMessage();
      msg.setFrom(from);
      msg.setTo(u.str("email"));
      msg.setSubject("Recuperación DentalCloud");
      msg.setText(
              "Tu código es "
                      + code
                      + ". Expira en 15 minutos. Si no lo solicitaste, ignora este mensaje.");
      org.springframework.transaction.support.TransactionSynchronizationManager
              .registerSynchronization(
                      new org.springframework.transaction.support.TransactionSynchronization() {
                        public void afterCommit() {
                          Thread.startVirtualThread(
                                  () -> {
                                    try {
                                      mail.send(msg);
                                    } catch (Exception e) {
                                      System.err.println("No se pudo entregar el correo de recuperación");
                                    }
                                  });
                        }
                      });
    }
    return Map.of("message", "Si la cuenta existe recibirás un correo");
  }

  @Transactional(noRollbackFor = ApiException.class)
  @Override
  public Object verify(VerifyRequestDto request) {
    db.audit();
    var u = account(request.email());
    var v =
            u == null
                    ? null
                    : db.first(
                    "select * from recuperacion_contrasenas where usuario_id=? and usado_el is null and"
                    + " verificado_el is null and intentos<5 and expira_el>now() order by creado_el"
                    + " desc limit 1 for update",
                    u.id());
    if (v == null
            || !java.security.MessageDigest.isEqual(
            v.str("hash_codigo").getBytes(),
            jwt.digest("code" + u.id(), request.code()).getBytes())) {
      if (v != null)
        db.run("update recuperacion_contrasenas set intentos=intentos+1 where id=?", v.id());
      throw new ApiException(400, "Código inválido o vencido");
    }
    String raw = jwt.opaque();
    db.run(
            "update recuperacion_contrasenas set verificado_el=now(),hash_permiso=? where id=?",
            jwt.digest("reset", raw),
            v.id());
    return Map.of("resetToken", raw);
  }

  @Override
  public Object reset(ResetRequestDto request) {
    db.audit();
    var u =
            db.first(
                    "select u.id from usuarios u join recuperacion_contrasenas x on x.usuario_id=u.id where"
                            + " u.activo and x.hash_permiso=? and x.verificado_el is not null and x.usado_el is"
                            + " null and x.expira_el>now() for update of u,x",
                    jwt.digest("reset", request.resetToken()));
    check(u != null, 401, "Permiso inválido");
    return password(u.id(), request.newPassword());
  }

  @Override
  public Object change(ChangeRequestDto request) {
    db.audit();
    var u = account(SessionUser.current().email());
    check(
            u != null && encoder.matches(request.currentPassword(), u.str("hash_contrasena")),
            401,
            "Clave incorrecta");
    return password(u.id(), request.newPassword());
  }
}
