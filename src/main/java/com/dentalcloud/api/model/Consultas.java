package com.dentalcloud.api.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "consultas", schema = "dental")
@org.hibernate.annotations.DynamicInsert
public class Consultas {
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

  @Column(name = "cita_id")
  private UUID citaId;

  @Column(name = "fecha")
  private OffsetDateTime fecha;

  @Column(name = "motivo")
  private String motivo;

  @Column(name = "diagnostico")
  private String diagnostico;

  @Column(name = "cie10")
  private String cie10;

  @Column(name = "notas")
  private String notas;

  @Column(name = "receta")
  private String receta;

  @Column(name = "estado")
  private String estado;

  @Column(name = "eliminado_el")
  private OffsetDateTime eliminadoEl;
}
