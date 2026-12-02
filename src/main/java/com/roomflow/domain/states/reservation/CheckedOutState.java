package com.roomflow.domain.states.reservation;

import com.roomflow.domain.exceptions.InvalidStateTransitionException;

public class CheckedOutState implements ReservationState {

    @Override public void onConfirm(ReservationStateContext ctx) {
        throw new InvalidStateTransitionException("Reservation is already completed.");
    }
    @Override public void onCheckIn(ReservationStateContext ctx) {
        throw new InvalidStateTransitionException("Reservation is already completed.");
    }
    @Override public void onCheckOut(ReservationStateContext ctx) {
        throw new InvalidStateTransitionException("Reservation is already checked out.");
    }
    @Override public void onCancel(ReservationStateContext ctx) {
        throw new InvalidStateTransitionException("Cannot cancel a completed reservation.");
    }
    @Override public String getStateName() { return "CheckedOut"; }
}
