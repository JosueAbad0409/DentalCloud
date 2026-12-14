package com.dentalcloud.api.data;

import com.dentalcloud.api.repository.*;
import com.dentalcloud.api.service.implementation.ClinicalWorkflow;
import com.dentalcloud.api.service.mapper.Ecuador;
import java.time.*;
import java.util.*;
import org.springframework.boot.*;
import org.springframework.core.env.Environment;

@org.springframework.stereotype.Component
@lombok.RequiredArgsConstructor
public class DataInitializer implements ApplicationRunner {
  private final DentalRepository db;
  private final Environment env;
  private final ClinicalWorkflow flow;
  private final org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder encoder;

  @Override
  @org.springframework.transaction.annotation.Transactional
  public void run(ApplicationArguments args) {
    boolean demo = env.getProperty("SEED_DEMO", Boolean.class, false);
    var password = env.getRequiredProperty("ADMIN_PASSWORD");
    if (password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72
        || password.length() < 9) throw new IllegalStateException("ADMIN_PASSWORD inválida");
    if (env.matchesProfiles("prod")
        && (demo
            || password.length() < 16
            || password.contains("Admin123*")
            || !"s3".equals(env.getProperty("STORAGE"))
            || !env.getRequiredProperty("S3_ENDPOINT").startsWith("https://")
            || !env.getRequiredProperty("DB_URL").contains("sslmode=verify-full")
            || !env.getProperty("SMTP_TLS", Boolean.class, false)
            || Arrays.stream(env.getRequiredProperty("CORS_ORIGINS").split(","))
                .anyMatch(v -> !v.trim().startsWith("https://"))))
      throw new IllegalStateException("Revisa la configuración de producción");
    db.one("select pg_advisory_xact_lock(81193)");
    if (db.first("select id from usuarios limit 1") == null)
      db.run(
          "insert into usuarios(email,nombre,rol,hash_contrasena)"
              + " values(?,'Administrador','admin',?)",
          env.getProperty("ADMIN_EMAIL", "admin@dentalcloud.com"),
          encoder.encode(password));
    if (demo && db.first("select id from pacientes limit 1") == null) demo();
  }

  private void demo() {
    String[] names = {"Ana", "Carlos", "Inés", "José", "Sofía", "Luis", "Eva", "Mateo"};
    var docs = db.list("select id from doctores order by nombre");
    for (int i = 0; i < names.length; i++) {
      String prefix = "17000000" + i,
          doc =
              java.util.stream.IntStream.range(0, 10)
                  .mapToObj(k -> prefix + k)
                  .filter(Ecuador::cedula)
                  .findFirst()
                  .orElseThrow();
      var patient =
          db.insert(
              "pacientes",
              Row.of(
                  "nombres",
                  names[i],
                  "apellidos",
                  "Demo " + (i + 1),
                  "tipo_identificacion",
                  "cedula",
                  "numero_identificacion",
                  doc,
                  "fecha_nacimiento",
                  (1985 + i) + "-06-12",
                  "telefono",
                  "+59399000000" + i,
                  "email",
                  "demo" + i + "@example.org",
                  "contacto_emergencia",
                  Map.of("nombre", "Contacto Demo", "telefono", "+593990000010"),
                  "anamnesis",
                  Map.of("antecedentes", "Paciente ficticio", "alergias", "Sin datos")));
      var id = patient.id();
      var doctor = docs.get(i % docs.size()).id();
      if (i == 0) {
        var teeth =
            Map.of(
                    18,
                    "ausente",
                    36,
                    "endodoncia",
                    16,
                    "obturacion",
                    26,
                    "caries",
                    46,
                    "caries",
                    21,
                    "corona")
                .entrySet()
                .stream()
                .map(e -> Row.of("pieza", e.getKey(), "estado", e.getValue()))
                .toList();
        flow.chart(id, Row.of("denticion", "adulto", "dientes", teeth), null);
      }
      if (i < 5)
        db.run(
            "insert into citas(paciente_id,doctor_id,inicia_el,termina_el,duracion_minutos,motivo)"
                + " values(?,?,current_date+?*interval '1 hour',current_date+?*interval '1"
                + " hour'+interval '30 minutes',30,'Control')",
            id,
            doctor,
            8 + i,
            8 + i);
      if (i < 2) {
        var t =
            db.one(
                "select id,precio from tratamientos where codigo=?",
                i == 0 ? "REST-04" : "PREV-01");
        var date = OffsetDateTime.now().minusDays(i + 1);
        flow.createEntry(
            id,
            Row.of(
                "paciente_id",
                id,
                "doctor_id",
                doctor,
                "fecha",
                date,
                "motivo",
                "Control previo",
                "procedimientos",
                List.of(
                    Row.of(
                        "tratamiento_id",
                        t.id(),
                        "cantidad",
                        1,
                        "precio_unitario",
                        t.get("precio"))),
                "metodo",
                "efectivo",
                "monto_pagado",
                10),
            true,
            date);
      }
    }
  }
}
