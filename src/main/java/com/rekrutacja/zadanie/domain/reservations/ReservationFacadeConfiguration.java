package com.rekrutacja.zadanie.domain.reservations;

class ReservationFacadeConfiguration {

    static ReservationFacade createReservationFacade(
            ReservationRepository reservationRepository
    ){
        ReservationAdder reservationAdder = new ReservationAdder(reservationRepository);
        ReservationCancel reservationCancel = new ReservationCancel(reservationRepository);
        ReservationRetriever reservationRetriever = new ReservationRetriever(reservationRepository);
        return new ReservationFacade(reservationAdder, reservationCancel, reservationRetriever);
    }
}
