package com.dentalcloud.api.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.time.*;
import java.util.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "recuperacion_contrasenas", schema = "dental")
@org.hibernate.annotations.DynamicInsert
public class RecuperacionContrasenas {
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

  @JsonIgnore
  @Column(name = "hash_codigo")
  private String hashCodigo;

  @Column(name = "intentos")
  private Integer intentos;

  @Column(name = "expira_el")
  private OffsetDateTime expiraEl;

  @Column(name = "verificado_el")
  private OffsetDateTime verificadoEl;

  @JsonIgnore
  @Column(name = "hash_permiso")
  private String hashPermiso;

  @Column(name = "usado_el")
  private OffsetDateTime usadoEl;
}
