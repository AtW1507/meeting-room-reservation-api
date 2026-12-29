package com.rekrutacja.zadanie.domain.reservations;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Optional;

interface ReservationRepository extends Repository<Reservation, Long> {

    Reservation save(Reservation reservation);

    Page<Reservation> findAll(Pageable pageable);

    Page<Reservation> findAllByRoomName(Pageable pageable, String roomName);

    Optional<Reservation> findByReservationId(Long reservationId);

    @Query(value = """
        SELECT EXISTS (
            SELECT 1
            FROM reservation
            WHERE room_name = :roomName
              AND reservation_status = :status
              AND start_reservation_date < :newReservationEnd
              AND end_reservation_date > :newReservationStart
        )
        """, nativeQuery = true)
    boolean existsOverlappingReservation(
            @Param("roomName") String roomName,
            @Param("newReservationStart") LocalDateTime newReservationStart,
            @Param("newReservationEnd") LocalDateTime newReservationEnd,
            @Param("status") String status
    );
}
