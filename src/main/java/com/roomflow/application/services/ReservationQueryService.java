package com.roomflow.application.services;

import com.roomflow.application.ports.output.ReservationRepository;
import com.roomflow.domain.entities.Reservation;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Reusable query operations on reservations.
 * Used by ViewGuestReservationsUseCaseImpl and report use cases.
 * SRP: only reads — no state transitions, no persistence writes.
 */
public class ReservationQueryService {

    private final ReservationRepository reservationRepository;

    public ReservationQueryService(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    public List<Reservation> getActiveReservationsForGuest(String guestId) {
        return reservationRepository.findByGuestId(guestId).stream()
            .filter(Reservation::isActive)
            .collect(Collectors.toList());
    }

    public List<Reservation> getAllReservationsForGuest(String guestId) {
        return reservationRepository.findByGuestId(guestId);
    }

    public List<Reservation> getAllReservations() {
        return reservationRepository.findAll();
    }
}
