package com.dentalcloud.api.dto.request;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record PlantillaRequestDto(
    @Size(min = 1, max = 250) @NotBlank String nombre,
    @Size(min = 1, max = 12000) @NotBlank String contenido) {}
