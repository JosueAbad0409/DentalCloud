package com.dentalcloud.api.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "horarios_atencion", schema = "dental")
@org.hibernate.annotations.DynamicInsert
public class HorariosAtencion {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id")
  private UUID id;

  @Column(name = "creado_el", insertable = false, updatable = false)
  private OffsetDateTime creadoEl;

  @Column(name = "actualizado_el", insertable = false, updatable = false)
  private OffsetDateTime actualizadoEl;

  @Column(name = "dia")
  private Integer dia;

  @Column(name = "apertura")
  private LocalTime apertura;

  @Column(name = "cierre")
  private LocalTime cierre;
}
