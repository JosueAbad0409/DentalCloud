package com.dentalcloud.api.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "registro_auditoria", schema = "dental")
@org.hibernate.annotations.DynamicInsert
public class RegistroAuditoria {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id")
  private UUID id;

  @Column(name = "creado_el", insertable = false, updatable = false)
  private OffsetDateTime creadoEl;

  @Column(name = "actualizado_el", insertable = false, updatable = false)
  private OffsetDateTime actualizadoEl;

  @Column(name = "usuario_id")
  private UUID usuarioId;

  @Column(name = "accion")
  private String accion;

  @Column(name = "entidad")
  private String entidad;

  @Column(name = "entidad_id")
  private String entidadId;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(name = "cambios")
  private Map<String, Object> cambios;

  @org.hibernate.annotations.ColumnTransformer(write = "?::inet")
  @Column(name = "direccion_ip")
  private String direccionIp;
}
