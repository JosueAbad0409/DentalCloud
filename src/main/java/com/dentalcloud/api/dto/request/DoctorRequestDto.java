package com.dentalcloud.api.dto.request;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record DoctorRequestDto(
    @Size(min = 1, max = 250) @NotBlank String nombre,
    @Size(min = 1, max = 250) @NotBlank String especialidad,
    @Size(min = 0, max = 250) @Pattern(regexp = "#[0-9a-fA-F]{6}") @NotBlank String color,
    @Size(min = 0, max = 250) @Pattern(regexp = "[+]593[2-9][0-9]{7,8}") String telefono,
    @Size(min = 0, max = 254) @Email String email,
    Boolean activo) {}
