package com.dentalcloud.api.dto.request;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record RefreshRequestDto(@Size(min = 64, max = 64) @NotBlank String refreshToken) {}
