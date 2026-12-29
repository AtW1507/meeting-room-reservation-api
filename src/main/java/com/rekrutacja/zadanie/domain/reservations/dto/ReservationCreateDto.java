package com.rekrutacja.zadanie.domain.reservations.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record ReservationCreateDto(
        @NotBlank
        @Size(max = 250)
        String roomName,
        @NotBlank
        @Size(max = 100)
        String personMakingTheReservation,
        @NotNull
        LocalDateTime startReservationDate,
        @NotNull
        LocalDateTime endReservationDate
) {
}
