package com.dentalcloud.api.model;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "plantillas_consentimiento", schema = "dental")
@org.hibernate.annotations.DynamicInsert
public class PlantillasConsentimiento {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id")
  private UUID id;

  @Column(name = "creado_el", insertable = false, updatable = false)
  private OffsetDateTime creadoEl;

  @Column(name = "actualizado_el", insertable = false, updatable = false)
  private OffsetDateTime actualizadoEl;

  @Column(name = "nombre")
  private String nombre;

  @Column(name = "contenido")
  private String contenido;

  @Column(name = "activo")
  private Boolean activo;
}
