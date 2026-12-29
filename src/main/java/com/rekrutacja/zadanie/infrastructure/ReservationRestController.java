package com.rekrutacja.zadanie.infrastructure;

import com.rekrutacja.zadanie.domain.reservations.ReservationFacade;
import com.rekrutacja.zadanie.domain.reservations.dto.ReservationCancellationDto;
import com.rekrutacja.zadanie.domain.reservations.dto.ReservationCreateDto;
import com.rekrutacja.zadanie.domain.reservations.dto.ReservationResponseDto;
import com.rekrutacja.zadanie.infrastructure.dto.ReservationPageResponseDto;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1")
@AllArgsConstructor
class ReservationRestController {

    private final ReservationFacade reservationFacade;

    @GetMapping("/reservations")
    public ResponseEntity<ReservationPageResponseDto> getReservations(
            @RequestParam(required = false) String roomName,
            @RequestParam(defaultValue = "START_RESERVATION_DATE")
            ReservationSortField sortField,
            @RequestParam(defaultValue = "ASC") Sort.Direction direction,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        Sort sort = Sort.by(direction, sortField.property());

        if (sortField != ReservationSortField.RESERVATION_ID) {
            sort = sort.and(Sort.by("reservationId"));
        }

        Pageable pageable = PageRequest.of(
                Math.max(page, 0),
                Math.min(Math.max(size, 1), 20),
                sort
        );

        Page<ReservationResponseDto> reservations;

        if (roomName == null || roomName.isBlank()) {
            reservations = reservationFacade.retrieveAllReservation(pageable);
        } else {
            reservations = reservationFacade.retrieveReservationByRoomName(
                    pageable, roomName
            );
        }

        ReservationPageResponseDto response = new ReservationPageResponseDto(
                reservations.getContent(),
                reservations.getTotalElements(),
                reservations.getTotalPages(),
                reservations.getNumber(),
                reservations.getSize()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/reservations/{reservationId}")
    public ResponseEntity<ReservationResponseDto> getReservationById(@PathVariable Long reservationId) {
        ReservationResponseDto responseDto = reservationFacade.retrieveReservationById(reservationId);
        return ResponseEntity.ok(responseDto);
    }
    @PostMapping("/reservations")
    public ResponseEntity<ReservationResponseDto> addReservation(@RequestBody @Valid ReservationCreateDto dto){
        ReservationResponseDto reservationResponseDto = reservationFacade.addReservation(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(reservationResponseDto);
    }
    @PatchMapping("/reservations/{reservationId}/cancel")
    public ResponseEntity<ReservationResponseDto> cancelReservation(@PathVariable Long reservationId,@Valid @RequestBody ReservationCancellationDto dto){
        ReservationResponseDto reservationResponseDto = reservationFacade.cancelReservation(reservationId, dto);
        return ResponseEntity.ok(reservationResponseDto);
    }

}
