package com.dentalcloud.api.dto.request;

import jakarta.validation.constraints.*;

public record SpecialtyRequestDto(@NotBlank @Size(max = 250) String nombre) {}
