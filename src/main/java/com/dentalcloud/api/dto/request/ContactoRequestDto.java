package com.dentalcloud.api.dto.request;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record ContactoRequestDto(
    @Size(min = 1, max = 250) @NotBlank String nombre,
    @Size(min = 0, max = 250) @Pattern(regexp = "[+]593[2-9][0-9]{7,8}") @NotBlank String telefono,
    @Size(min = 1, max = 250) String parentesco) {}
