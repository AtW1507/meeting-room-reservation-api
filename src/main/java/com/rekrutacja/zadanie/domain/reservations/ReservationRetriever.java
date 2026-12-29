package com.rekrutacja.zadanie.domain.reservations;

import com.rekrutacja.zadanie.domain.reservations.dto.ReservationResponseDto;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
class ReservationRetriever {

    private final ReservationRepository reservationRepository;

    Page<ReservationResponseDto> retrieveReservationsByNameRoom(Pageable pageable, String nameRoom){
        Page<Reservation> allReservations = reservationRepository.findAllByRoomName(pageable, nameRoom);
        return allReservations.map(ReservationMapper::mapFromReservationToReservationResponseDto);
    }

    ReservationResponseDto retrieveReservationById(Long reservationId){
        Reservation reservationById = reservationRepository.findByReservationId(reservationId)
                .orElseThrow(() -> new ReservationNotFoundException(reservationId.toString()));
        return ReservationMapper.mapFromReservationToReservationResponseDto(reservationById);
    }
    Page<ReservationResponseDto> retrieveAllReservations(Pageable pageable){
        Page<Reservation> allReservations = reservationRepository.findAll(pageable);
        return allReservations.map(ReservationMapper::mapFromReservationToReservationResponseDto);
    }
}
