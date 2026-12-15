package com.dentalcloud.api;

import static org.junit.jupiter.api.Assertions.*;

import com.dentalcloud.api.repository.Row;
import java.net.URI;
import java.net.http.*;
import java.sql.DriverManager;
import java.util.*;
import java.util.concurrent.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.*;
import tools.jackson.databind.*;

@EnabledIfEnvironmentVariable(named = "RUN_DB_TESTS", matches = "true")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DentalIntegrationTest {
  static final String root =
      "jdbc:postgresql://127.0.0.1:"
          + Integer.parseInt(System.getenv().getOrDefault("TEST_DB_PORT", "5432"))
          + "/";
  static final String database = "dental_test_" + UUID.randomUUID().toString().replace("-", "");
  static final String user = System.getenv().getOrDefault("TEST_DB_USER", "dental"),
      password = System.getenv().getOrDefault("TEST_DB_PASSWORD", "local_dental");

  @DynamicPropertySource
  static void properties(DynamicPropertyRegistry reg) throws Exception {
    try (var connection = DriverManager.getConnection(root + "postgres", user, password);
        var s = connection.createStatement()) {
      s.execute("create database " + database);
    }
    reg.add("spring.datasource.url", () -> root + database);
    reg.add("spring.datasource.username", () -> user);
    reg.add("spring.datasource.password", () -> password);
    reg.add("spring.flyway.enabled", () -> "true");
    reg.add("spring.mail.host", () -> "127.0.0.1");
    reg.add("spring.mail.port", () -> "1");
    reg.add("ADMIN_EMAIL", () -> "admin@dentalcloud.com");
    reg.add("ADMIN_PASSWORD", () -> "Admin123*");
    reg.add("SEED_DEMO", () -> "true");
    reg.add("STORAGE", () -> "local");
    reg.add("FILE_DIR", () -> "target/" + database);
    String jwt = UUID.randomUUID().toString() + UUID.randomUUID();
    reg.add("JWT_SECRET", () -> jwt);
  }

  @AfterAll
  void cleanup() throws Exception {
    try (var connection = DriverManager.getConnection(root + "postgres", user, password);
        var s = connection.createStatement()) {
      s.execute("drop database if exists " + database + " with (force)");
    }
  }

  @LocalServerPort int port;
  @Autowired JdbcTemplate sql;
  @Autowired ObjectMapper json;
  @Autowired com.dentalcloud.api.security.jwt.JwtGenerator jwt;
  final HttpClient http =
      HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NORMAL).build();
  String token, p, d, base;
  final Map<String, String> login =
      Map.of("email", "admin@dentalcloud.com", "password", "Admin123*");

  @BeforeAll
  void start() throws Exception {
    base = "http://127.0.0.1:" + port + "/api/v1";
    token = post("/auth/login", login, 200).get("accessToken").asString();
    p =
        sql.queryForObject(
            "select id::text from pacientes order by numero_expediente limit 1", String.class);
    d = get("/doctors").get(0).get("id").asString();
  }

  HttpResponse<String> send(String method, String path, Object data, String auth) throws Exception {
    var builder =
        HttpRequest.newBuilder(URI.create(base + path)).header("Content-Type", "application/json");
    if (auth != null) builder.header("Authorization", "Bearer " + auth);
    return http.send(
        builder
            .method(
                method,
                data == null
                    ? HttpRequest.BodyPublishers.noBody()
                    : HttpRequest.BodyPublishers.ofString(json.writeValueAsString(data)))
            .build(),
        HttpResponse.BodyHandlers.ofString());
  }

  JsonNode call(String method, String path, Object data, int status) throws Exception {
    var r = send(method, path, data, token);
    assertEquals(status, r.statusCode(), path + " " + (r.statusCode() == status ? "" : r.body()));
    return json.readTree(r.body());
  }

  JsonNode post(String path, Object data, int status) throws Exception {
    return call("POST", path, data, status);
  }

  JsonNode get(String path) throws Exception {
    return call("GET", path, null, 200);
  }

  @Test
  void swaggerAndAuth() throws Exception {
    var response =
        http.send(
            HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + "/api/docs")).build(),
            HttpResponse.BodyHandlers.ofString());
    assertEquals(200, response.statusCode());
    assertTrue(response.body().contains("Swagger"));
    assertEquals(401, send("GET", "/patients", null, null).statusCode());
    assertEquals(401, send("GET", "/patients", null, "incorrecto").statusCode());
    assertFalse(get("/auth/me").has("sid"));
  }

  @Test
  void reading() throws Exception {
    for (var path :
        List.of(
            "/settings",
            "/notifications/summary",
            "/dashboard/summary",
            "/reports/production",
            "/audit-logs",
            "/patients/" + p,
            "/treatments",
            "/invoices",
            "/billing/cash-register",
            "/appointments",
            "/cie10",
            "/consent-templates",
            "/settings/schedule",
            "/users")) get(path);
    assertTrue(
        get("/settings/schedule")
            .get("horarios")
            .get(0)
            .get("apertura")
            .asString()
            .startsWith("08:00"));
    assertEquals(15, get("/cie10").size());
    assertEquals(12, get("/treatments").size());
  }

  @Test
  void charts() throws Exception {
    var path = "/patients/" + p + "/odontograms";
    var first = get(path).get(0);
    assertEquals(32, first.get("dientes").size());
    assertEquals(2, first.get("summaryCounters").get("caries").asInt());
    var next =
        post(
            path,
            Row.of(
                "denticion",
                "infantil",
                "dientes",
                List.of(Map.of("pieza", 55, "estado", "resina"))),
            201);
    assertEquals(20, next.get("dientes").size());
    assertEquals(2, next.get("version").asInt());
    assertEquals("resina", next.get("dientes").get(0).get("estado").asString());
    post(path, Row.of("denticion", "infantil", "dientes", List.of(Map.of("pieza", 18))), 400);
  }

  @Test
  void simultaneousAppointments() throws Exception {
    var b =
        Row.of(
            "paciente_id",
            p,
            "doctor_id",
            d,
            "inicia_el",
            "2035-05-12T10:00:00-05:00",
            "duracion_minutos",
            30);
    try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
      var x = pool.submit(() -> send("POST", "/appointments", b, token));
      var y = pool.submit(() -> send("POST", "/appointments", b, token));
      var responses = List.of(x.get(), y.get());
      assertEquals(
          List.of(201, 409), responses.stream().map(HttpResponse::statusCode).sorted().toList());
      assertTrue(
          responses.stream().anyMatch(r -> r.body().contains("10:00") && r.body().contains("Ana")));
    }
    var next =
        post("/appointments", new Row(b).with("inicia_el", "2035-05-12T10:30:00-05:00"), 201);
    call("PUT", "/appointments/" + next.get("id").asString(), b, 409);
  }

  List<Row> lines() {
    return List.of(
        Row.of(
            "descripcion",
            "Libre",
            "precio_unitario",
            50,
            "cantidad",
            2,
            "porcentaje_descuento",
            10));
  }

  @Test
  void atomicConsultation() throws Exception {
    String cid =
        post(
                "/appointments",
                Row.of(
                    "paciente_id",
                    p,
                    "doctor_id",
                    d,
                    "inicia_el",
                    "2036-02-01T11:00:00-05:00",
                    "duracion_minutos",
                    45),
                201)
            .get("id")
            .asString();
    var b =
        Row.of(
            "cita_id",
            cid,
            "paciente_id",
            p,
            "doctor_id",
            d,
            "procedimientos",
            lines(),
            "metodo",
            "tarjeta",
            "cuotas",
            3,
            "monto_pagado",
            200,
            "odontograma",
            Row.of("denticion", "adulto", "dientes", List.of()));
    int n = sql.queryForObject("select count(*) from consultas", Integer.class);
    post("/consultations", b, 400);
    assertEquals(n, sql.queryForObject("select count(*) from consultas", Integer.class));
    assertEquals(
        "agendada",
        sql.queryForObject("select estado from citas where id=?::uuid", String.class, cid));
    var c = post("/consultations", b.with("monto_pagado", 3.5), 201);
    var f = c.get("factura");
    assertEquals(13.5, f.get("impuesto").asDouble());
    assertEquals(103.5, f.get("total").asDouble());
    assertEquals(100, f.get("saldo").asInt());
    get("/consultations/" + c.get("id").asString());
    assertEquals(
        "atendida",
        sql.queryForObject("select estado from citas where id=?::uuid", String.class, cid));
  }

  @Test
  void partialPayment() throws Exception {
    var f = post("/invoices", Row.of("paciente_id", p, "detalles", lines()), 201);
    String path = "/invoices/" + f.get("id").asString();
    try (var pool = Executors.newVirtualThreadPerTaskExecutor()) {
      var pay = Map.of("metodo", "efectivo", "monto", 60);
      var a = pool.submit(() -> send("POST", path + "/payments", pay, token));
      var b = pool.submit(() -> send("POST", path + "/payments", pay, token));
      assertEquals(
          List.of(201, 400),
          List.of(a.get(), b.get()).stream().map(HttpResponse::statusCode).sorted().toList());
    }
    assertEquals(43.5, get(path).get("saldo").asDouble());
    post(path + "/void", Map.of(), 400);
    post(path + "/void", Map.of("motivo_anulacion", "Corrección"), 201);
    assertEquals("Anulada", get(path).get("estado").asString());
    post(path + "/payments", Map.of("metodo", "efectivo", "monto", 1), 409);
    assertTrue(
        sql.queryForObject(
            "select count(*)>0 from registro_auditoria where accion='ANULAR' and usuario_id is not"
                + " null and direccion_ip is not null",
            Boolean.class));
  }

  @Test
  void files() throws Exception {
    String content = "prueba\u0000datos",
        payload =
            "--dental\r\n"
                + "Content-Disposition: form-data; name=\"files\"; filename=\"data.xyz\"\r\n"
                + "Content-Type: application/octet-stream\r\n\r\n"
                + content
                + "\r\n--dental--\r\n";
    var upload =
        http.send(
            HttpRequest.newBuilder(URI.create(base + "/patients/" + p + "/files"))
                .header("Authorization", "Bearer " + token)
                .header("Content-Type", "multipart/form-data; boundary=dental")
                .POST(HttpRequest.BodyPublishers.ofString(payload))
                .build(),
            HttpResponse.BodyHandlers.ofString());
    assertEquals(201, upload.statusCode(), upload.body());
    var file = json.readTree(upload.body()).get(0);
    assertFalse(file.has("clave"));
    String path = "/files/" + file.get("id").asString();
    assertEquals(content, send("GET", path + "/download", null, token).body());
    call("DELETE", path, null, 200);
    call("GET", path + "/download", null, 404);
  }

  @Test
  void rotations() throws Exception {
    var old = post("/auth/login", login, 200);
    var q = Map.of("refreshToken", old.get("refreshToken").asString());
    var fresh = post("/auth/refresh", q, 200);
    post("/auth/refresh", q, 401);
    assertEquals(
        401, send("GET", "/auth/me", null, old.get("accessToken").asString()).statusCode());
    var access = fresh.get("accessToken").asString();
    assertEquals(200, send("POST", "/auth/logout", null, access).statusCode());
    assertEquals(401, send("GET", "/auth/me", null, access).statusCode());
  }

  @Test
  void receptionAndRecovery() throws Exception {
    String email = "desk@example.org", pass = "PruebaUsuario.123";
    var user =
        post(
            "/users",
            Map.of("nombre", "Recepción", "rol", "recepcion", "email", email, "password", pass),
            201);
    var session =
        post("/auth/login", Map.of("email", email, "password", pass), 200)
            .get("accessToken")
            .asString();
    assertEquals(
        403, send("GET", "/patients/" + p + "/clinical-entries", null, session).statusCode());
    for (int i = 0; i < 5; i++)
      post("/auth/login", Map.of("email", email, "password", "incorrecta"), 401);
    post("/auth/login", Map.of("email", email, "password", pass), 401);
    post("/auth/forgot-password", Map.of("email", email), 200);
    String uid = user.get("id").asString();
    sql.update(
        "update recuperacion_contrasenas set hash_codigo=? where usuario_id=?::uuid",
        jwt.digest("code" + uid, "012345"),
        uid);
    var reset = post("/auth/verify-reset-code", Map.of("email", email, "code", "012345"), 200);
    var body =
        Map.of("resetToken", reset.get("resetToken").asString(), "newPassword", "OtraClave.2026");
    post("/auth/reset-password", body, 200);
    post("/auth/reset-password", body, 401);
    assertEquals(401, send("GET", "/auth/me", null, session).statusCode());
  }

  @Test
  void patientsAndClinicalEntries() throws Exception {
    var profile =
        Row.of(
            "tipo_identificacion",
            "cedula",
            "numero_identificacion",
            "1710034064",
            "nombres",
            "Nombre",
            "apellidos",
            "Prueba",
            "telefono",
            "+593991234567",
            "fecha_nacimiento",
            "1990-01-01",
            "anamnesis",
            Map.of("alergias", List.of("ejemplo")));
    post("/patients", profile, 400);
    profile.put("numero_identificacion", "1710034065");
    var created = post("/patients", profile, 201);
    post("/patients", profile, 409);
    String path = "/patients/" + created.get("id").asString();
    assertEquals("1990-01-01", get(path).get("fecha_nacimiento").asString());
    call("PUT", path, profile.with("nombres", "Actualizado"), 200);
    var entry =
        post(path + "/clinical-entries", Row.of("doctor_id", d, "procedimientos", lines()), 201);
    var route = path + "/clinical-entries/" + entry.get("id").asString();
    call(
        "PUT", route, Row.of("doctor_id", d, "procedimientos", lines(), "motivo", "Revisión"), 200);
    assertEquals("Revisión", get(route).get("motivo").asString());
    call("DELETE", route, null, 200);
    call("DELETE", path, null, 200);
    call("GET", path, null, 404);
    post("/patients", profile, 201);
  }

  @Test
  void plansAndConsent() throws Exception {
    String path = "/patients/" + p;
    var plan = post(path + "/treatment-plans", Row.of("nombre", "Plan", "items", lines()), 201);
    var out = post(path + "/treatment-plans/" + plan.get("id").asString() + "/approve", null, 201);
    assertEquals("en_proceso", out.get("items").get(0).get("estado").asString());
    var template = get("/consent-templates").get(0);
    var c =
        post(
            path + "/consents",
            Row.of(
                "plantilla_id",
                template.get("id").asString(),
                "aceptante",
                "Representante",
                "identificacion_aceptante",
                "1710034065",
                "firma",
                "firma de prueba"),
            201);
    assertEquals(template.get("contenido"), c.get("contenido"));
    get(path + "/consents");
  }

  @Test
  void doctorScope() throws Exception {
    var account =
        Row.of(
            "email",
            "doctor@example.org",
            "nombre",
            "Doctor",
            "password",
            "ClaveDoctor.123",
            "rol",
            "doctor",
            "doctor_id",
            d);
    post("/users", account, 201);
    var t = post("/auth/login", account.only("email password"), 200).get("accessToken").asString();
    var other =
        sql.queryForObject(
            "select id::text from doctores where id<>?::uuid limit 1", String.class, d);
    assertEquals(
        403,
        send(
                "POST",
                "/appointments",
                Row.of(
                    "paciente_id",
                    p,
                    "doctor_id",
                    other,
                    "inicia_el",
                    "2035-03-04T10:00:00-05:00",
                    "duracion_minutos",
                    30),
                t)
            .statusCode());
    assertEquals(403, send("GET", "/billing/cash-register", null, t).statusCode());
    assertEquals(200, send("GET", "/patients/" + p + "/clinical-entries", null, t).statusCode());
  }

  @Test
  void apiContract() throws Exception {
    var actual =
        json.readTree(
            http.send(
                    HttpRequest.newBuilder(
                            URI.create("http://127.0.0.1:" + port + "/api/generated"))
                        .build(),
                    HttpResponse.BodyHandlers.ofString())
                .body());
    var doc = json.readTree(getClass().getResourceAsStream("/static/openapi.json"));
    int count = 0;
    for (String path : doc.get("paths").propertyNames()) {
      var operations = doc.get("paths").get(path);
      for (String method : operations.propertyNames()) {
        assertTrue(actual.get("paths").path("/api/v1" + path).has(method), method + " " + path);
        count++;
      }
    }
    assertEquals(76, count);
  }

  @Test
  void specialtyAndAccount() throws Exception {
    var specialty = post("/specialties", Row.of("nombre", " Cirugía  oral "), 201);
    assertEquals("Cirugía oral", specialty.get("nombre").asString());
    assertEquals(2, specialty.size());
    assertEquals(
        409, send("POST", "/specialties", Row.of("nombre", "cirugía oral"), token).statusCode());
    String id = specialty.get("id").asString();
    var account =
        Row.of(
            "email",
            "equipo@example.org",
            "rol",
            "doctor",
            "nombre",
            "Zoe",
            "password",
            "ClaveEquipo.123",
            "especialidad_id",
            id);
    var created = post("/users", account, 201);
    assertFalse(created.has("hash_contrasena"));
    assertEquals(409, send("DELETE", "/specialties/" + id, null, token).statusCode());
    call("PUT", "/specialties/" + id, Row.of("nombre", "Cirugía bucal"), 200);
    call(
        "PUT",
        "/users/" + created.get("id").asString(),
        account.only("nombre email especialidad_id").with("nombre", "Zoe Pérez"),
        200);
    assertEquals(
        "Zoe Pérez / Cirugía bucal",
        sql.queryForObject(
            "select d.nombre || ' / ' || e.nombre from doctores d join especialidades e on"
                + " d.especialidad_id=e.id where d.id=?::uuid",
            String.class,
            created.get("doctor_id").asString()));
  }
}
