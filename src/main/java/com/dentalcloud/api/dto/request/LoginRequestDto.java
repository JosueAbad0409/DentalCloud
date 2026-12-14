package com.dentalcloud.api.dto.request;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record LoginRequestDto(
    @Size(min = 0, max = 254) @Email @NotBlank String email,
    @Size(min = 1, max = 250) @NotBlank String password) {}
