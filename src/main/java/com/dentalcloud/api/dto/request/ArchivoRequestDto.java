package com.dentalcloud.api.dto.request;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record ArchivoRequestDto(
    @Size(min = 1, max = 250) String nombre,
    @Size(min = 1, max = 250) String categoria,
    @Size(min = 0, max = 12000) String descripcion) {}
