package com.dentalcloud.api.dto.request;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record UserRequestDto(
    @Size(min = 0, max = 254) @Email @NotBlank String email,
    @Size(min = 1, max = 250) @NotBlank String nombre,
    @Size(min = 12, max = 250) @NotBlank String password,
    @Size(min = 0, max = 250) @Pattern(regexp = "admin|recepcion|doctor") @NotBlank String rol,
    UUID doctor_id,
    UUID especialidad_id,
    @Size(max = 40) String telefono,
    @Pattern(regexp = "#[a-fA-F0-9]{6}") String color) {}
