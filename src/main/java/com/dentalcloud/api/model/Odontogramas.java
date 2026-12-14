package com.dentalcloud.api.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "odontogramas", schema = "dental")
@org.hibernate.annotations.DynamicInsert
public class Odontogramas {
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

  @Column(name = "consulta_id")
  private UUID consultaId;

  @Column(name = "version")
  private Integer version;

  @Column(name = "denticion")
  private String denticion;

  @Column(name = "observaciones")
  private String observaciones;
}
