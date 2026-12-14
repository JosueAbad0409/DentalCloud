package com.dentalcloud.api.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "odontograma_dientes", schema = "dental")
@org.hibernate.annotations.DynamicInsert
public class OdontogramaDientes {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id")
  private UUID id;

  @Column(name = "creado_el", insertable = false, updatable = false)
  private OffsetDateTime creadoEl;

  @Column(name = "actualizado_el", insertable = false, updatable = false)
  private OffsetDateTime actualizadoEl;

  @Column(name = "odontograma_id")
  private UUID odontogramaId;

  @Column(name = "pieza")
  private Integer pieza;

  @org.hibernate.annotations.ColumnTransformer(write = "?::estado_dental")
  @Column(name = "estado")
  private String estado;

  @Column(name = "notas")
  private String notas;
}
