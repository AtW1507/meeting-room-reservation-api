package com.rekrutacja.zadanie.domain.reservations;

import com.rekrutacja.zadanie.domain.reservations.dto.ReservationCancellationDto;
import com.rekrutacja.zadanie.domain.reservations.dto.ReservationResponseDto;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@AllArgsConstructor
class ReservationCancel {

    private final ReservationRepository reservationRepository;

    @Transactional
    ReservationResponseDto cancelReservation(Long reservationId, ReservationCancellationDto cancellationDto) {
        Reservation reservation = reservationRepository.findByReservationId(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException(reservationId.toString()));
        reservation.cancelReservationRoom(
                cancellationDto.cancelledBy()
        );
        return ReservationMapper.mapFromReservationToReservationResponseDto(reservation);
    }
}
