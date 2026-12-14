package com.dentalcloud.api.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record DienteRequestDto(
    @NotNull Integer pieza,
    @Size(min = 0, max = 250) String estado,
    @Size(min = 0, max = 12000) String notas,
    @Size(min = 0, max = 5) List<@NotNull @Valid SuperficieRequestDto> superficies) {}
