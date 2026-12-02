package com.roomflow.domain.states.reservation;

import com.roomflow.domain.exceptions.InvalidStateTransitionException;

public class CancelledState implements ReservationState {

    @Override public void onConfirm(ReservationStateContext ctx) {
        throw new InvalidStateTransitionException("Reservation has been cancelled.");
    }
    @Override public void onCheckIn(ReservationStateContext ctx) {
        throw new InvalidStateTransitionException("Reservation has been cancelled.");
    }
    @Override public void onCheckOut(ReservationStateContext ctx) {
        throw new InvalidStateTransitionException("Reservation has been cancelled.");
    }
    @Override public void onCancel(ReservationStateContext ctx) {
        throw new InvalidStateTransitionException("Reservation is already cancelled.");
    }
    @Override public String getStateName() { return "Cancelled"; }
}
