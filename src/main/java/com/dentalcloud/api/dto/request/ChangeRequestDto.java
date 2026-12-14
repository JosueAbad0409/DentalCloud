package com.dentalcloud.api.dto.request;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record ChangeRequestDto(
    @Size(min = 1, max = 250) @NotBlank String currentPassword,
    @Size(min = 12, max = 250) @NotBlank String newPassword) {}
