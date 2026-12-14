package com.dentalcloud.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record PacienteRequestDto(
    @Size(min = 0, max = 250) @Pattern(regexp = "cedula|ruc|pasaporte") @NotBlank
        String tipo_identificacion,
    @Size(min = 1, max = 250) @NotBlank String numero_identificacion,
    @Size(min = 1, max = 250) @NotBlank String nombres,
    @Size(min = 1, max = 250) @NotBlank String apellidos,
    @PastOrPresent @NotNull LocalDate fecha_nacimiento,
    @Size(min = 1, max = 250) String sexo,
    @Size(min = 0, max = 250) @Pattern(regexp = "[+]593[2-9][0-9]{7,8}") String telefono,
    @Size(min = 0, max = 254) @Email String email,
    @Size(min = 1, max = 250) String direccion,
    @Valid ContactoRequestDto contacto_emergencia,
    Map<String, Object> anamnesis,
    @Size(min = 0, max = 250) String estado) {}
