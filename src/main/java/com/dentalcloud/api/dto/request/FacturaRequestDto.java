package com.dentalcloud.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public record FacturaRequestDto(
    @Size(min = 0, max = 250) @Pattern(regexp = "efectivo|tarjeta|transferencia") String metodo,
    Integer cuotas,
    @Size(min = 1, max = 250) String referencia,
    @DecimalMin("0") @Digits(integer = 8, fraction = 2) BigDecimal monto_pagado,
    @NotNull UUID paciente_id,
    @Size(min = 1, max = 100) @NotNull List<@NotNull @Valid LineaRequestDto> detalles) {}
