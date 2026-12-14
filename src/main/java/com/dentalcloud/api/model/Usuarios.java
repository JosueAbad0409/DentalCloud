package com.dentalcloud.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "usuarios", schema = "dental")
@org.hibernate.annotations.DynamicInsert
public class Usuarios {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id")
  private UUID id;

  @Column(name = "creado_el", insertable = false, updatable = false)
  private OffsetDateTime creadoEl;

  @Column(name = "actualizado_el", insertable = false, updatable = false)
  private OffsetDateTime actualizadoEl;

  @Column(name = "email")
  private String email;

  @Column(name = "nombre")
  private String nombre;

  @JsonIgnore
  @Column(name = "hash_contrasena")
  private String hashContrasena;

  @org.hibernate.annotations.ColumnTransformer(write = "?::rol_usuario")
  @Column(name = "rol")
  private String rol;

  @Column(name = "doctor_id")
  private UUID doctorId;

  @Column(name = "activo")
  private Boolean activo;

  @Column(name = "intentos_fallidos")
  private Integer intentosFallidos;

  @Column(name = "bloqueado_hasta")
  private OffsetDateTime bloqueadoHasta;
}
