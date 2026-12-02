package com.roomflow.application.ports.input;

import com.roomflow.domain.entities.Guest;
import com.roomflow.domain.entities.Reservation;
import java.util.List;

/**
 * Input Port — staff access to all reservations.
 * Used by receptionists and managers to find reservation IDs for check-in/check-out.
 * Authorization enforced in implementation (RECEPTIONIST role minimum).
 */
public interface ViewAllReservationsUseCase {
    /** Returns all reservations in the system (active + historical). */
    List<Reservation> getAll(Guest actor);

    /** Returns only active (Confirmed + CheckedIn) reservations. */
    List<Reservation> getActive(Guest actor);
}
