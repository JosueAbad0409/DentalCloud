package com.dentalcloud.api.dto.response;

public record LoginResponseDto(
        String accessToken,
        String refreshToken,
        int expiresIn,
        com.dentalcloud.api.repository.Row user) {}
