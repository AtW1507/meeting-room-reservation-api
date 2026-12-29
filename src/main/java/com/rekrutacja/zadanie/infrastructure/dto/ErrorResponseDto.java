package com.rekrutacja.zadanie.infrastructure.dto;

import java.time.Instant;

public record ErrorResponseDto(
        int status,
        String message,
        Instant timestamp
) {
}