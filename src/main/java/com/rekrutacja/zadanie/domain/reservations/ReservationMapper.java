package com.rekrutacja.zadanie.domain.reservations;

import com.rekrutacja.zadanie.domain.reservations.dto.ReservationCreateDto;
import com.rekrutacja.zadanie.domain.reservations.dto.ReservationResponseDto;

class ReservationMapper {
    public static Reservation mapFromCreateReservationDtoToReservation(ReservationCreateDto dto){
        return Reservation.builder()
                .roomName(dto.roomName())
                .personMakingTheReservation(dto.personMakingTheReservation())
                .startReservationDate(dto.startReservationDate())
                .endReservationDate(dto.endReservationDate())
                .build();
    }
    public static ReservationResponseDto mapFromReservationToReservationResponseDto(Reservation reservation){
        return ReservationResponseDto.builder()
                .reservationId(reservation.getReservationId())
                .roomName(reservation.getRoomName())
                .personMakingTheReservation(reservation.getPersonMakingTheReservation())
                .startReservationDate(reservation.getStartReservationDate())
                .endReservationDate(reservation.getEndReservationDate())
                .reservationStatus(reservation.getReservationStatus())
                .cancelledBy(reservation.getCancelledBy())
                .createAt(reservation.getCreateAt())
                .build();
    }
}
