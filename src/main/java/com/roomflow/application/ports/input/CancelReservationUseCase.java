package com.roomflow.application.ports.input;

import com.roomflow.domain.entities.Reservation;

/** Attempts to cancel a reservation; respects the CancellationPolicy. */
public interface CancelReservationUseCase {
    /**
     * @return the cancelled Reservation, or throws ReservationException if policy rejects.
     */
    Reservation execute(String reservationId, String requestingUserId);
}
