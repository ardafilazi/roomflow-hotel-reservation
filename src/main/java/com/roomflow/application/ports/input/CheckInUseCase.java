package com.roomflow.application.ports.input;

import com.roomflow.domain.entities.Guest;
import com.roomflow.domain.entities.Reservation;

/** Transitions reservation to CheckedIn and room to Occupied. */
public interface CheckInUseCase {
    Reservation execute(String reservationId, Guest actor);
}
