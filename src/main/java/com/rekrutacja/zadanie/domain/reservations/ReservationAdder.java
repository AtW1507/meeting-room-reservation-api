package com.rekrutacja.zadanie.domain.reservations;

import com.rekrutacja.zadanie.domain.reservations.dto.ReservationCreateDto;
import com.rekrutacja.zadanie.domain.reservations.dto.ReservationResponseDto;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@AllArgsConstructor
class ReservationAdder {

    private final ReservationRepository reservationRepository;

    ReservationResponseDto addReservation(ReservationCreateDto reservationCreateDto){
        if(!reservationCreateDto.startReservationDate().isBefore(reservationCreateDto.endReservationDate())){
            throw new InvalidReservationDateException("Start date must be before end date");
        }
        if(hasReservationConflict(reservationCreateDto)){
            throw new ReservationTimeConflictException("This date is busy");
        }
        Reservation reservation = ReservationMapper.mapFromCreateReservationDtoToReservation(reservationCreateDto);
        Reservation reservationSaved = reservationRepository.save(reservation);
        return ReservationMapper.mapFromReservationToReservationResponseDto(reservationSaved);
    }

    private boolean hasReservationConflict(ReservationCreateDto createDto){
        LocalDateTime newReservationStart = createDto.startReservationDate();
        LocalDateTime endReservationDate = createDto.endReservationDate();

        return reservationRepository.existsOverlappingReservation(
                createDto.roomName(),
                newReservationStart,
                endReservationDate,
                ReservationStatus.ACTIVE.name()
        );
    }

}

