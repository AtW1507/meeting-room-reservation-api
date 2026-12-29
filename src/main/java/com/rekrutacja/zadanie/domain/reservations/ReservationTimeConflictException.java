package com.rekrutacja.zadanie.domain.reservations;

public class ReservationTimeConflictException extends RuntimeException {
    public ReservationTimeConflictException(String message) {
        super(message);
    }
}
