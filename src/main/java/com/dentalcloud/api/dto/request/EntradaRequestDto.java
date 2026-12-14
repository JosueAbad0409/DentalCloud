package com.dentalcloud.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record EntradaRequestDto(
    @NotNull UUID doctor_id,
    OffsetDateTime fecha,
    @Size(min = 0, max = 12000) String motivo,
    @Size(min = 0, max = 12000) String diagnostico,
    @Size(min = 1, max = 250) String cie10,
    @Size(min = 0, max = 12000) String notas,
    @Size(min = 0, max = 12000) String receta,
    @Size(min = 1, max = 100) @NotNull List<@NotNull @Valid LineaRequestDto> procedimientos) {}
