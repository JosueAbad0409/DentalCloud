package com.dentalcloud.api.model;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "tratamientos", schema = "dental")
@org.hibernate.annotations.DynamicInsert
public class Tratamientos {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id")
  private UUID id;

  @Column(name = "creado_el", insertable = false, updatable = false)
  private OffsetDateTime creadoEl;

  @Column(name = "actualizado_el", insertable = false, updatable = false)
  private OffsetDateTime actualizadoEl;

  @Column(name = "categoria_id")
  private UUID categoriaId;

  @Column(name = "codigo")
  private String codigo;

  @Column(name = "nombre")
  private String nombre;

  @Column(name = "precio")
  private BigDecimal precio;

  @Column(name = "activo")
  private Boolean activo;

  @Column(name = "eliminado_el")
  private OffsetDateTime eliminadoEl;
}
