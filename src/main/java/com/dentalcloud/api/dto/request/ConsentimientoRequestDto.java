package com.dentalcloud.api.dto.request;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record ConsentimientoRequestDto(
    @NotNull UUID plantilla_id,
    @Size(min = 1, max = 250) @NotBlank String aceptante,
    @Size(min = 1, max = 250) String identificacion_aceptante,
    @Size(min = 1, max = 400000) @NotBlank String firma) {}
