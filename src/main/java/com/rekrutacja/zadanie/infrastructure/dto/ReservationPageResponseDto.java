package com.rekrutacja.zadanie.infrastructure.dto;

import com.rekrutacja.zadanie.domain.reservations.dto.ReservationResponseDto;

import java.util.List;

public record ReservationPageResponseDto(
        List<ReservationResponseDto> content,
        long totalElements,
        int totalPages,
        int page,
        int size
) {
}
