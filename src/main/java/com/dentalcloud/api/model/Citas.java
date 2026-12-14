package com.dentalcloud.api.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "citas", schema = "dental")
@org.hibernate.annotations.DynamicInsert
public class Citas {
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

  @Column(name = "doctor_id")
  private UUID doctorId;

  @Column(name = "inicia_el")
  private OffsetDateTime iniciaEl;

  @Column(name = "termina_el")
  private OffsetDateTime terminaEl;

  @Column(name = "duracion_minutos")
  private Integer duracionMinutos;

  @Column(name = "motivo")
  private String motivo;

  @Column(name = "notas")
  private String notas;

  @org.hibernate.annotations.ColumnTransformer(write = "?::estado_cita")
  @Column(name = "estado")
  private String estado;
}
