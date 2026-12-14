package com.dentalcloud.api.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public record TratamientoRequestDto(
    @Size(min = 1, max = 250) @NotBlank String codigo,
    @Size(min = 1, max = 250) @NotBlank String nombre,
    @NotNull UUID categoria_id,
    @DecimalMin("0") @Digits(integer = 8, fraction = 2) @NotNull BigDecimal precio,
    Boolean activo) {}
