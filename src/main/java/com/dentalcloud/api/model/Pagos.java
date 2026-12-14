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
@Table(name = "pagos", schema = "dental")
@org.hibernate.annotations.DynamicInsert
public class Pagos {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id")
  private UUID id;

  @Column(name = "creado_el", insertable = false, updatable = false)
  private OffsetDateTime creadoEl;

  @Column(name = "actualizado_el", insertable = false, updatable = false)
  private OffsetDateTime actualizadoEl;

  @Column(name = "factura_id")
  private UUID facturaId;

  @Column(name = "monto")
  private BigDecimal monto;

  @org.hibernate.annotations.ColumnTransformer(write = "?::metodo_pago")
  @Column(name = "metodo")
  private String metodo;

  @Column(name = "cuotas")
  private Integer cuotas;

  @Column(name = "referencia")
  private String referencia;

  @Column(name = "fecha")
  private OffsetDateTime fecha;
}
