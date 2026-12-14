package com.dentalcloud.api.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "consentimientos_pacientes", schema = "dental")
@org.hibernate.annotations.DynamicInsert
public class ConsentimientosPacientes {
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

  @Column(name = "plantilla_id")
  private UUID plantillaId;

  @Column(name = "contenido")
  private String contenido;

  @Column(name = "aceptante")
  private String aceptante;

  @Column(name = "identificacion_aceptante")
  private String identificacionAceptante;

  @Column(name = "firma")
  private String firma;
}
