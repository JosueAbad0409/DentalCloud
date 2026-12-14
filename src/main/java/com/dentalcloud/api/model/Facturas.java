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
@Table(name = "facturas", schema = "dental")
@org.hibernate.annotations.DynamicInsert
public class Facturas {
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

  @Column(name = "numero_factura", insertable = false, updatable = false)
  private String numeroFactura;

  @Column(name = "fecha")
  private OffsetDateTime fecha;

  @Column(name = "subtotal")
  private BigDecimal subtotal;

  @Column(name = "porcentaje_impuesto")
  private BigDecimal porcentajeImpuesto;

  @Column(name = "impuesto")
  private BigDecimal impuesto;

  @Column(name = "total")
  private BigDecimal total;

  @Column(name = "monto_pagado")
  private BigDecimal montoPagado;

  @Column(name = "saldo", insertable = false, updatable = false)
  private BigDecimal saldo;

  @org.hibernate.annotations.ColumnTransformer(write = "?::estado_factura")
  @Column(name = "estado")
  private String estado;

  @Column(name = "motivo_anulacion")
  private String motivoAnulacion;

  @Column(name = "anulada_el")
  private OffsetDateTime anuladaEl;
}
