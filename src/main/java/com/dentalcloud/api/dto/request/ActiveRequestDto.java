package com.dentalcloud.api.dto.request;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record ActiveRequestDto(@NotNull Boolean activo) {}
