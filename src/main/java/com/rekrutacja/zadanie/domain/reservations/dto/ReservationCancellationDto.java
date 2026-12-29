package com.rekrutacja.zadanie.domain.reservations.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Builder;

@Builder
public record ReservationCancellationDto(
        @NotBlank
        String cancelledBy
) {
}
