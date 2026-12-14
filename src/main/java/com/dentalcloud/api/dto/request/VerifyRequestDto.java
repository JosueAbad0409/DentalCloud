package com.dentalcloud.api.dto.request;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record VerifyRequestDto(
    @Size(min = 0, max = 254) @Email @NotBlank String email,
    @Size(min = 0, max = 250) @Pattern(regexp = "[0-9]{6}") @NotBlank String code) {}
