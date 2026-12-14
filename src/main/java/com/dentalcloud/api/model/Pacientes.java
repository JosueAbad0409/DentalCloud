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
@Table(name = "pacientes", schema = "dental")
@org.hibernate.annotations.DynamicInsert
public class Pacientes {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(name = "id")
  private UUID id;

  @Column(name = "creado_el", insertable = false, updatable = false)
  private OffsetDateTime creadoEl;

  @Column(name = "actualizado_el", insertable = false, updatable = false)
  private OffsetDateTime actualizadoEl;

  @Column(name = "numero_expediente", insertable = false, updatable = false)
  private String numeroExpediente;

  @Column(name = "tipo_identificacion")
  private String tipoIdentificacion;

  @Column(name = "numero_identificacion")
  private String numeroIdentificacion;

  @Column(name = "nombres")
  private String nombres;

  @Column(name = "apellidos")
  private String apellidos;

  @Column(name = "fecha_nacimiento")
  private LocalDate fechaNacimiento;

  @Column(name = "sexo")
  private String sexo;

  @Column(name = "telefono")
  private String telefono;

  @Column(name = "email")
  private String email;

  @Column(name = "direccion")
  private String direccion;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(name = "contacto_emergencia")
  private Map<String, Object> contactoEmergencia;

  @JdbcTypeCode(SqlTypes.JSON)
  @Column(name = "anamnesis")
  private Map<String, Object> anamnesis;

  @Column(name = "estado")
  private String estado;

  @Column(name = "eliminado_el")
  private OffsetDateTime eliminadoEl;
}
