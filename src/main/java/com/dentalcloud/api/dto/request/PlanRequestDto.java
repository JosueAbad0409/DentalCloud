package com.dentalcloud.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record PlanRequestDto(
    @Size(min = 1, max = 250) @NotBlank String nombre,
    @Size(min = 0, max = 12000) String notas,
    @Size(min = 1, max = 100) @NotNull List<@NotNull @Valid LineaRequestDto> items) {}
