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
@Table(name = "procedimientos_consulta", schema = "dental")
@org.hibernate.annotations.DynamicInsert
public class ProcedimientosConsulta {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id")
  private UUID id;

  @Column(name = "creado_el", insertable = false, updatable = false)
  private OffsetDateTime creadoEl;

  @Column(name = "actualizado_el", insertable = false, updatable = false)
  private OffsetDateTime actualizadoEl;

  @Column(name = "consulta_id")
  private UUID consultaId;

  @Column(name = "tratamiento_id")
  private UUID tratamientoId;

  @Column(name = "descripcion")
  private String descripcion;

  @Column(name = "pieza")
  private Integer pieza;

  @Column(name = "cantidad")
  private Integer cantidad;

  @Column(name = "precio_unitario")
  private BigDecimal precioUnitario;

  @Column(name = "porcentaje_descuento")
  private BigDecimal porcentajeDescuento;

  @Column(name = "total_linea", insertable = false, updatable = false)
  private BigDecimal totalLinea;
}
