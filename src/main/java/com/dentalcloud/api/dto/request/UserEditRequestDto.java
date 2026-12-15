package com.dentalcloud.api.dto.request;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record UserEditRequestDto(
    @Size(min = 0, max = 254) @Email @NotBlank String email,
    @Size(min = 1, max = 250) @NotBlank String nombre,
    UUID especialidad_id,
    @Size(max = 40) String telefono,
    @Pattern(regexp = "#[a-fA-F0-9]{6}") String color) {}
