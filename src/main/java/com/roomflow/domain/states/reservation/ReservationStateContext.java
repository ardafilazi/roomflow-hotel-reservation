package com.roomflow.domain.states.reservation;

import com.roomflow.domain.exceptions.InvalidStateTransitionException;

/** Callback so state objects can update the Reservation's current state. */
public interface ReservationStateContext {
    void setState(ReservationState newState);
}
