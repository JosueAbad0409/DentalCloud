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
@Table(name = "archivos_pacientes", schema = "dental")
@org.hibernate.annotations.DynamicInsert
public class ArchivosPacientes {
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

  @Column(name = "nombre")
  private String nombre;

  @Column(name = "categoria")
  private String categoria;

  @JsonIgnore
  @Column(name = "clave")
  private String clave;

  @Column(name = "mime")
  private String mime;

  @Column(name = "bytes")
  private Integer bytes;

  @Column(name = "checksum_sha256")
  private String checksumSha256;

  @Column(name = "descripcion")
  private String descripcion;
}
