package com.dentalcloud.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record AgendaRequestDto(
    @Size(min = 0, max = 7) @NotNull List<@NotNull @Valid HorarioRequestDto> horarios) {}
