package com.dentalcloud.api.dto.request;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record CitaRequestDto(
    @NotNull UUID paciente_id,
    @NotNull UUID doctor_id,
    @NotNull OffsetDateTime inicia_el,
    @NotNull Integer duracion_minutos,
    @Size(min = 0, max = 250) String estado,
    @Size(min = 0, max = 12000) String motivo,
    @Size(min = 0, max = 12000) String notas) {}
