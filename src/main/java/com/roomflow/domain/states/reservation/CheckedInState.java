package com.roomflow.domain.states.reservation;

import com.roomflow.domain.exceptions.InvalidStateTransitionException;

public class CheckedInState implements ReservationState {

    @Override public void onCheckOut(ReservationStateContext ctx) { ctx.setState(new CheckedOutState()); }

    @Override public void onConfirm(ReservationStateContext ctx) {
        throw new InvalidStateTransitionException("Reservation is already checked in.");
    }
    @Override public void onCheckIn(ReservationStateContext ctx) {
        throw new InvalidStateTransitionException("Guest is already checked in.");
    }
    @Override public void onCancel(ReservationStateContext ctx) {
        throw new InvalidStateTransitionException(
            "Cannot cancel a reservation while the guest is checked in.");
    }
    @Override public String getStateName() { return "CheckedIn"; }
}
