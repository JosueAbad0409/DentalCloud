package com.dentalcloud.api.dto.request;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record ResetRequestDto(
    @Size(min = 64, max = 64) @NotBlank String resetToken,
    @Size(min = 12, max = 250) @NotBlank String newPassword) {}
