package com.dentalcloud.api.dto.request;

import jakarta.validation.constraints.*;
import java.time.*;
import java.util.*;

public record SuperficieRequestDto(
    @Size(min = 0, max = 250)
        @Pattern(regexp = "vestibular|lingual|mesial|distal|oclusal")
        @NotBlank
        String superficie,
    @Size(min = 0, max = 250) @NotBlank String estado) {}
