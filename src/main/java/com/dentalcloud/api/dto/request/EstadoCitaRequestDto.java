package com.dentalcloud.api.dto.request;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record EstadoCitaRequestDto(@Size(min = 0, max = 250) @NotBlank String estado) {}
