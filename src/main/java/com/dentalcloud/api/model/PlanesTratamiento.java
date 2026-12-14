package com.dentalcloud.api.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "planes_tratamiento", schema = "dental")
@org.hibernate.annotations.DynamicInsert
public class PlanesTratamiento {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id")
  private UUID id;

  @Column(name = "creado_el", insertable = false, updatable = false)
  private OffsetDateTime creadoEl;

  @Column(name = "actualizado_el", insertable = false, updatable = false)
  private OffsetDateTime actualizadoEl;

  @Column(name = "paciente_id")
  private UUID pacienteId;

  @Column(name = "nombre")
  private String nombre;

  @Column(name = "notas")
  private String notas;

  @Column(name = "estado")
  private String estado;

  @Column(name = "aprobado_el")
  private OffsetDateTime aprobadoEl;
}
