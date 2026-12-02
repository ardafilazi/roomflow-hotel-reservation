package com.roomflow.application.ports.output;

import com.roomflow.domain.entities.Reservation;
import java.util.List;
import java.util.Optional;

/**
 * Output Port — ReservationRepository.
 *
 * DIP demonstration: Application layer defines this interface.
 * InMemoryReservationRepository (infrastructure) implements it.
 * Application NEVER imports the concrete class — only this abstraction.
 *
 * ISP: only reservation-specific operations, no room or user methods.
 */
public interface ReservationRepository {
    void              save(Reservation reservation);
    Optional<Reservation> findById(String id);
    List<Reservation> findByGuestId(String guestId);
    List<Reservation> findByRoomNumber(String roomNumber);
    List<Reservation> findAll();
}
