package com.dentalcloud.api.dto.request;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record AnulacionRequestDto(@Size(min = 1, max = 250) @NotBlank String motivo_anulacion) {}
