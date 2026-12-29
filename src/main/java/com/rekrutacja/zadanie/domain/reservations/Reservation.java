package com.rekrutacja.zadanie.domain.reservations;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.time.LocalDateTime;

@Entity
@NoArgsConstructor
@Getter(AccessLevel.PACKAGE)
class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long reservationId;
    private String roomName;
    private String personMakingTheReservation;
    private LocalDateTime startReservationDate;
    private LocalDateTime endReservationDate;
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ReservationStatus reservationStatus = ReservationStatus.ACTIVE;
    private String cancelledBy;
    @Column(nullable = false)
    private Instant createAt;

    @Builder
    Reservation(Long reservationId, String roomName, String personMakingTheReservation, LocalDateTime startReservationDate, LocalDateTime endReservationDate, String cancelledBy) {
        this.reservationId = reservationId;
        this.roomName = roomName;
        this.personMakingTheReservation = personMakingTheReservation;
        this.startReservationDate = startReservationDate;
        this.endReservationDate = endReservationDate;
        this.cancelledBy = cancelledBy;
        this.createAt = Instant.now();
    }

    void cancelReservationRoom(String cancelledBy) {
        if (reservationStatus != ReservationStatus.ACTIVE) {
            throw new InvalidReservationStatusException("Only active reservations can be canceled");
        }
        this.reservationStatus = ReservationStatus.CANCELLED;
        this.cancelledBy = cancelledBy;

    }


}
