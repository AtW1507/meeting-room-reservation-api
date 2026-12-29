package com.rekrutacja.zadanie.domain.reservations;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

class InMemoryReservationRepositoryImpl implements ReservationRepository {

    private final Map<Long, Reservation> db = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong();

    @Override
    public Reservation save(Reservation reservation) {
        if (reservation.getReservationId() == null) {
            long reservationId = idGenerator.incrementAndGet();
            ReflectionTestUtils.setField(reservation, "reservationId", reservationId);
        }
        db.put(reservation.getReservationId(), reservation);
        return reservation;
    }

    @Override
    public Page<Reservation> findAll(Pageable pageable) {
        List<Reservation> allReservation = new ArrayList<>(db.values());
        allReservation.sort(Comparator.comparing(Reservation::getReservationId));

        int start = (int) Math.min(pageable.getOffset(), allReservation.size());
        int end = Math.min(start + pageable.getPageSize(), allReservation.size());
        List<Reservation> reservationsOnPage = allReservation.subList(start, end);
        return new PageImpl<>(reservationsOnPage, pageable, allReservation.size());
    }

    @Override
    public Page<Reservation> findAllByRoomName(Pageable pageable, String roomName) {
        List<Reservation> reservations = db.values()
                .stream()
                .filter(reservation -> reservation.getRoomName().equals(roomName))
                .sorted(Comparator.comparing(Reservation::getReservationId))
                .toList();
        int start = (int) Math.min(pageable.getOffset(), reservations.size());
        int end = Math.min(start + pageable.getPageSize(), reservations.size());
        List<Reservation> reservationsOnPage = reservations.subList(start, end);
        return new PageImpl<>(reservationsOnPage, pageable, reservations.size());
    }

    @Override
    public Optional<Reservation> findByReservationId(Long reservationId) {
        Reservation reservation = db.get(reservationId);
        return Optional.ofNullable(reservation);
    }

    @Override
    public boolean existsOverlappingReservation(String roomName, LocalDateTime newReservationStart, LocalDateTime newReservationEnd, String status) {
        return db.values().stream()
                .filter(reservation -> reservation.getRoomName().equals(roomName))
                .filter(reservation -> reservation.getReservationStatus().name().equals(status))
                .anyMatch(reservation -> reservation.getStartReservationDate().isBefore(newReservationEnd)
                        && reservation.getEndReservationDate().isAfter(newReservationStart));
    }
}
