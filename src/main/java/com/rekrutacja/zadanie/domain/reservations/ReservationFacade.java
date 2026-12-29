package com.rekrutacja.zadanie.domain.reservations;

import com.rekrutacja.zadanie.domain.reservations.dto.ReservationCancellationDto;
import com.rekrutacja.zadanie.domain.reservations.dto.ReservationCreateDto;
import com.rekrutacja.zadanie.domain.reservations.dto.ReservationResponseDto;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ReservationFacade {

    private final ReservationAdder reservationAdder;
    private final ReservationCancel reservationCancel;
    private final ReservationRetriever reservationRetriever;

    public ReservationResponseDto addReservation(ReservationCreateDto dto) {
        return reservationAdder.addReservation(dto);
    }

    public Page<ReservationResponseDto> retrieveReservationByRoomName(Pageable pageable, String roomName) {
        return reservationRetriever.retrieveReservationsByNameRoom(pageable, roomName);
    }

    public Page<ReservationResponseDto> retrieveAllReservation(Pageable pageable) {
        return reservationRetriever.retrieveAllReservations(pageable);
    }

    public ReservationResponseDto retrieveReservationById(Long reservationId) {
        return reservationRetriever.retrieveReservationById(reservationId);
    }

    public ReservationResponseDto cancelReservation(Long reservationId, ReservationCancellationDto dto) {
        return reservationCancel.cancelReservation(reservationId, dto);
    }

}
