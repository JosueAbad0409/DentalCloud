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
@Table(name = "configuracion_clinica", schema = "dental")
@org.hibernate.annotations.DynamicInsert
public class ConfiguracionClinica {
  @Id
  @Column(name = "id")
  private Integer id;

  @Column(name = "creado_el", insertable = false, updatable = false)
  private OffsetDateTime creadoEl;

  @Column(name = "actualizado_el", insertable = false, updatable = false)
  private OffsetDateTime actualizadoEl;

  @Column(name = "nombre")
  private String nombre;

  @Column(name = "ruc")
  private String ruc;

  @Column(name = "porcentaje_impuesto")
  private BigDecimal porcentajeImpuesto;

  @Column(name = "moneda")
  private String moneda;

  @Column(name = "ciudad")
  private String ciudad;

  @Column(name = "pais")
  private String pais;

  @Column(name = "telefono")
  private String telefono;

  @Column(name = "direccion")
  private String direccion;

  @Column(name = "email")
  private String email;
}
