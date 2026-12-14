package com.dentalcloud.api.dto.request;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record ForgotRequestDto(@Size(min = 0, max = 254) @Email @NotBlank String email) {}
