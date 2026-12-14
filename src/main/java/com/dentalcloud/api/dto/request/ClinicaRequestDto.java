package com.dentalcloud.api.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public record ClinicaRequestDto(
    @Size(min = 1, max = 250) @NotBlank String nombre,
    @Size(min = 0, max = 250) @Pattern(regexp = "[0-9]{10}001") @NotBlank String ruc,
    @Size(min = 1, max = 250) @NotBlank String ciudad,
    @Size(min = 0, max = 250) @Pattern(regexp = "Ecuador") String pais,
    @Size(min = 0, max = 250) @Pattern(regexp = "USD") String moneda,
    @DecimalMin("0") @Digits(integer = 8, fraction = 2) @DecimalMax("100") @NotNull
        BigDecimal porcentaje_impuesto,
    @Size(min = 0, max = 250) @Pattern(regexp = "[+]593[2-9][0-9]{7,8}") String telefono,
    @Size(min = 0, max = 254) @Email String email,
    @Size(min = 1, max = 250) String direccion) {}
