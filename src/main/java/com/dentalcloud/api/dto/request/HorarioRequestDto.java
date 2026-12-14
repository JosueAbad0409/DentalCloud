package com.dentalcloud.api.dto.request;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record HorarioRequestDto(
    @NotNull Integer dia, @NotNull LocalTime apertura, @NotNull LocalTime cierre) {}
