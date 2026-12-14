package com.dentalcloud.api.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;

public record LineaRequestDto(
    UUID tratamiento_id,
    @Size(min = 1, max = 250) String descripcion,
    Integer pieza,
    Integer cantidad,
    @DecimalMin("0") @Digits(integer = 8, fraction = 2) @NotNull BigDecimal precio_unitario,
    @DecimalMin("0") @Digits(integer = 8, fraction = 2) @DecimalMax("100")
        BigDecimal porcentaje_descuento) {}
