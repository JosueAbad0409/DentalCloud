package com.dentalcloud.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record OdontogramaRequestDto(
    @Size(min = 0, max = 250) @Pattern(regexp = "adulto|infantil") @NotBlank String denticion,
    @Size(min = 0, max = 12000) String observaciones,
    @Size(min = 0, max = 32) @NotNull List<@NotNull @Valid DienteRequestDto> dientes) {}
