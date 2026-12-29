package com.rekrutacja.zadanie.domain.reservations;

import com.rekrutacja.zadanie.domain.reservations.dto.ReservationCancellationDto;
import com.rekrutacja.zadanie.domain.reservations.dto.ReservationCreateDto;
import com.rekrutacja.zadanie.domain.reservations.dto.ReservationResponseDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ReservationFacadeTest {

    ReservationFacade reservationFacade = ReservationFacadeConfiguration.createReservationFacade(new InMemoryReservationRepositoryImpl());

    @Test
    public void should_add_reservation() {
        //given
        LocalDateTime startReservation = LocalDateTime.of(2026, 11, 10, 14, 0, 0);
        LocalDateTime endReservation = LocalDateTime.of(2026, 11, 11, 14, 0, 0);
        ReservationCreateDto createDto = new ReservationCreateDto(
                "Conference room",
                "John John",
                startReservation,
                endReservation
        );
        //when
        ReservationResponseDto reservationResponseDto = reservationFacade.addReservation(createDto);
        //then
        assertThat(reservationResponseDto.reservationId()).isNotNull();
        assertThat(reservationResponseDto.roomName()).isEqualTo(createDto.roomName());
        assertThat(reservationResponseDto.personMakingTheReservation()).isEqualTo(createDto.personMakingTheReservation());
        assertThat(reservationResponseDto.startReservationDate()).isEqualTo(startReservation);
        assertThat(reservationResponseDto.endReservationDate()).isEqualTo(endReservation);
        assertThat(reservationResponseDto.reservationStatus()).isEqualTo(ReservationStatus.ACTIVE);
        assertThat(reservationResponseDto.cancelledBy()).isNull();
        assertThat(reservationResponseDto.createAt()).isNotNull();
    }

    @ParameterizedTest
    @CsvSource({
            "10, 14",
            "9, 11",
            "13, 15",
            "11, 13",
            "9, 15",
            "10, 12",
            "12, 14"
    })
    void should_throw_exception_when_reservation_time_conflicts(
            int startHour,
            int endHour
    ) {
        // given
        reservationFacade.addReservation(
                createReservationDto("Room A", 10, 14)
        );

        ReservationCreateDto secondReservation =
                createReservationDto("Room A", startHour, endHour);

        // when & then
        assertThatThrownBy(() ->
                reservationFacade.addReservation(secondReservation))
                .isInstanceOf(ReservationTimeConflictException.class)
                .hasMessage("This date is busy");
    }

    @Test
    void should_add_reservation_for_different_room_at_the_same_time() {
        // given
        reservationFacade.addReservation(
                createReservationDto("Room A", 10, 12)
        );

        ReservationCreateDto secondReservation =
                createReservationDto("Room B", 10, 12);

        // when
        ReservationResponseDto result =
                reservationFacade.addReservation(secondReservation);

        // then
        assertThat(result.reservationId()).isNotNull();
        assertThat(result.roomName()).isEqualTo("Room B");
        assertThat(result.reservationStatus())
                .isEqualTo(ReservationStatus.ACTIVE);
    }

    @Test
    void should_retrieve_reservation_by_id() {
        // given
        ReservationResponseDto addedReservation =
                reservationFacade.addReservation(
                        createReservationDto("Room A", 10, 12)
                );

        // when
        ReservationResponseDto result =
                reservationFacade.retrieveReservationById(
                        addedReservation.reservationId()
                );

        // then
        assertThat(result).isEqualTo(addedReservation);
    }

    @Test
    void should_throw_exception_when_reservation_does_not_exist() {
        // given
        Long reservationId = 999L;

        // when & then
        assertThatThrownBy(() ->
                reservationFacade.retrieveReservationById(reservationId))
                .isInstanceOf(ReservationNotFoundException.class);
    }

    @Test
    void should_cancel_active_reservation() {
        // given
        ReservationResponseDto addedReservation =
                reservationFacade.addReservation(
                        createReservationDto("Room A", 10, 12)
                );

        ReservationCancellationDto cancellationDto =
                new ReservationCancellationDto("Adam Kowalski");

        // when
        ReservationResponseDto result =
                reservationFacade.cancelReservation(
                        addedReservation.reservationId(),
                        cancellationDto
                );

        // then
        assertThat(result.reservationId())
                .isEqualTo(addedReservation.reservationId());

        assertThat(result.reservationStatus())
                .isEqualTo(ReservationStatus.CANCELLED);

        assertThat(result.cancelledBy())
                .isEqualTo("Adam Kowalski");

        assertThat(result.personMakingTheReservation())
                .isEqualTo("John John");
    }

    @Test
    void should_throw_exception_when_reservation_is_already_cancelled() {
        // given
        ReservationResponseDto reservation =
                reservationFacade.addReservation(
                        createReservationDto("Room A", 10, 12)
                );

        ReservationCancellationDto cancellationDto =
                new ReservationCancellationDto("Adam Kowalski");

        reservationFacade.cancelReservation(
                reservation.reservationId(),
                cancellationDto
        );

        // when & then
        assertThatThrownBy(() ->
                reservationFacade.cancelReservation(
                        reservation.reservationId(),
                        cancellationDto
                ))
                .isInstanceOf(InvalidReservationStatusException.class)
                .hasMessage("Only active reservations can be canceled");
    }

    @Test
    void should_throw_exception_when_cancelling_non_existing_reservation() {
        // given
        ReservationCancellationDto cancellationDto =
                new ReservationCancellationDto("Adam Kowalski");

        // when & then
        assertThatThrownBy(() ->
                reservationFacade.cancelReservation(999L, cancellationDto))
                .isInstanceOf(ReservationNotFoundException.class);
    }

    @Test
    void should_add_reservation_when_previous_was_cancelled() {
        // given
        ReservationCreateDto createDto =
                createReservationDto("Room A", 10, 12);

        ReservationResponseDto firstReservation =
                reservationFacade.addReservation(createDto);

        reservationFacade.cancelReservation(
                firstReservation.reservationId(),
                new ReservationCancellationDto("Adam Kowalski")
        );

        // when
        ReservationResponseDto secondReservation =
                reservationFacade.addReservation(createDto);

        // then
        assertThat(secondReservation.reservationId())
                .isNotEqualTo(firstReservation.reservationId());

        assertThat(secondReservation.reservationStatus())
                .isEqualTo(ReservationStatus.ACTIVE);

        assertThat(secondReservation.cancelledBy()).isNull();
    }

    @Test
    void should_retrieve_all_reservations() {
        // given
        reservationFacade.addReservation(
                createReservationDto("Room A", 10, 12)
        );

        reservationFacade.addReservation(
                createReservationDto("Room B", 13, 15)
        );

        PageRequest pageable = PageRequest.of(0, 10);

        // when
        Page<ReservationResponseDto> result =
                reservationFacade.retrieveAllReservation(pageable);

        // then
        assertThat(result.getTotalElements()).isEqualTo(2);
        assertThat(result.getContent()).hasSize(2);

        assertThat(result.getContent())
                .extracting(ReservationResponseDto::roomName)
                .containsExactlyInAnyOrder("Room A", "Room B");
    }

    @ParameterizedTest
    @CsvSource({
            "0, 2, 2, 2, false",
            "1, 2, 1, 2, true",
            "0, 3, 3, 1, true",
            "0, 1, 1, 3, false",
            "2, 1, 1, 3, true",
            "3, 2, 0, 2, true"
    })
    void should_return_paginated_reservations(
            int pageNumber,
            int pageSize,
            int expectedElements,
            int expectedTotalPages,
            boolean expectedLastPage
    ) {
        // given
        reservationFacade.addReservation(
                createReservationDto("Room A", 8, 10)
        );

        reservationFacade.addReservation(
                createReservationDto("Room A", 10, 12)
        );

        reservationFacade.addReservation(
                createReservationDto("Room A", 12, 14)
        );

        PageRequest pageable = PageRequest.of(pageNumber, pageSize);

        // when
        Page<ReservationResponseDto> result =
                reservationFacade.retrieveAllReservation(pageable);

        // then
        assertThat(result.getTotalElements()).isEqualTo(3);
        assertThat(result.getTotalPages()).isEqualTo(expectedTotalPages);
        assertThat(result.getNumber()).isEqualTo(pageNumber);
        assertThat(result.getContent()).hasSize(expectedElements);
        assertThat(result.isLast()).isEqualTo(expectedLastPage);

        for (int i = 0; i < expectedElements; i++) {
            int expectedStartHour = 8 + (pageNumber * pageSize + i) * 2;

            assertThat(result.getContent().get(i).startReservationDate().getHour())
                    .isEqualTo(expectedStartHour);
        }
    }


    @Test
    void should_return_empty_page_when_no_reservations_exist() {
        // given
        PageRequest pageable = PageRequest.of(0, 10);

        // when
        Page<ReservationResponseDto> result =
                reservationFacade.retrieveAllReservation(pageable);

        // then
        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isZero();
    }

    @ParameterizedTest
    @CsvSource({
            "8, 10",
            "14, 16",
            "6, 8",
            "16, 18"
    })
    void should_add_reservation_when_time_does_not_conflict(
            int startHour,
            int endHour
    ) {
        // given
        reservationFacade.addReservation(
                createReservationDto("Room A", 10, 14)
        );

        ReservationCreateDto secondReservation =
                createReservationDto("Room A", startHour, endHour);

        // when
        ReservationResponseDto result =
                reservationFacade.addReservation(secondReservation);

        // then
        assertThat(result.reservationId()).isNotNull();
        assertThat(result.reservationStatus())
                .isEqualTo(ReservationStatus.ACTIVE);
        assertThat(result.startReservationDate())
                .isEqualTo(secondReservation.startReservationDate());
        assertThat(result.endReservationDate())
                .isEqualTo(secondReservation.endReservationDate());
    }

    @ParameterizedTest
    @CsvSource({
            "14, 10",
            "12, 12",
            "18, 8"
    })
    void should_throw_exception_when_reservation_dates_are_invalid(
            int startHour,
            int endHour
    ) {
        // given
        ReservationCreateDto createDto =
                createReservationDto("Room A", startHour, endHour);

        // when & then
        assertThatThrownBy(() ->
                reservationFacade.addReservation(createDto))
                .isInstanceOf(InvalidReservationDateException.class);
    }

    @ParameterizedTest
    @CsvSource({
            "Room A, 2",
            "Room B, 1",
            "Room C, 0"
    })
    void should_retrieve_reservations_by_room_name(
            String roomName,
            int expectedReservations
    ) {
        // given
        reservationFacade.addReservation(
                createReservationDto("Room A", 10, 12)
        );

        reservationFacade.addReservation(
                createReservationDto("Room B", 13, 15)
        );

        reservationFacade.addReservation(
                createReservationDto("Room A", 16, 18)
        );

        PageRequest pageable = PageRequest.of(0, 10);

        // when
        Page<ReservationResponseDto> result =
                reservationFacade.retrieveReservationByRoomName(
                        pageable,
                        roomName
                );

        // then
        assertThat(result.getTotalElements())
                .isEqualTo(expectedReservations);

        assertThat(result.getContent())
                .hasSize(expectedReservations)
                .allMatch(reservation ->
                        reservation.roomName().equals(roomName));
    }

    @Test
    void should_retrieve_cancelled_reservation() {
        // given
        ReservationResponseDto reservation =
                reservationFacade.addReservation(
                        createReservationDto("Room A", 10, 12)
                );

        reservationFacade.cancelReservation(
                reservation.reservationId(),
                new ReservationCancellationDto("Adam Kowalski")
        );

        // when
        ReservationResponseDto result =
                reservationFacade.retrieveReservationById(
                        reservation.reservationId()
                );

        // then
        assertThat(result.reservationStatus())
                .isEqualTo(ReservationStatus.CANCELLED);
        assertThat(result.cancelledBy())
                .isEqualTo("Adam Kowalski");
        assertThat(result.reservationId())
                .isEqualTo(reservation.reservationId());
    }


    private ReservationCreateDto createReservationDto(
            String roomName,
            int startHour,
            int endHour
    ) {
        return new ReservationCreateDto(
                roomName,
                "John John",
                LocalDateTime.of(2030, 11, 10, startHour, 0),
                LocalDateTime.of(2030, 11, 10, endHour, 0)
        );
    }

}
