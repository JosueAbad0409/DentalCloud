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
@Table(name = "tokens_sesion", schema = "dental")
@org.hibernate.annotations.DynamicInsert
public class TokensSesion {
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
  @Column(name = "hash_token")
  private String hashToken;

  @Column(name = "agente_usuario")
  private String agenteUsuario;

  @org.hibernate.annotations.ColumnTransformer(write = "?::inet")
  @Column(name = "direccion_ip")
  private String direccionIp;

  @Column(name = "expira_el")
  private OffsetDateTime expiraEl;

  @Column(name = "revocado_el")
  private OffsetDateTime revocadoEl;
}
