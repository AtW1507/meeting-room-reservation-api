package com.rekrutacja.zadanie.domain.reservations.dto;

import com.rekrutacja.zadanie.domain.reservations.ReservationStatus;
import lombok.Builder;

import java.time.Instant;
import java.time.LocalDateTime;
@Builder
public record ReservationResponseDto(
        Long reservationId,
        String roomName,
        String personMakingTheReservation,
        LocalDateTime startReservationDate,
        LocalDateTime endReservationDate,
        ReservationStatus reservationStatus,
        String cancelledBy,
        Instant createAt

        ) {
}
