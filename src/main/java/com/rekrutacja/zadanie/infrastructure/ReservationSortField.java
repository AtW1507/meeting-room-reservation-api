package com.rekrutacja.zadanie.infrastructure;

public enum ReservationSortField {

    START_RESERVATION_DATE("startReservationDate"),
    END_RESERVATION_DATE("endReservationDate"),
    ROOM_NAME("roomName"),
    RESERVATION_ID("reservationId"),
    CREATE_AT("createAt");

    private final String property;

    ReservationSortField(String property) {
        this.property = property;
    }

    String property() {
        return property;
    }
}