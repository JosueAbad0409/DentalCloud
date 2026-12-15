package com.dentalcloud.api.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "doctores", schema = "dental")
@org.hibernate.annotations.DynamicInsert
public class Doctores {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id")
  private UUID id;

  @Column(name = "creado_el", insertable = false, updatable = false)
  private OffsetDateTime creadoEl;

  @Column(name = "actualizado_el", insertable = false, updatable = false)
  private OffsetDateTime actualizadoEl;

  @Column(name = "nombre")
  private String nombre;

  @Column(name = "especialidad_id")
  private UUID especialidadId;

  @Column(name = "color")
  private String color;

  @Column(name = "telefono")
  private String telefono;

  @Column(name = "email")
  private String email;

  @Column(name = "activo")
  private Boolean activo;
}
