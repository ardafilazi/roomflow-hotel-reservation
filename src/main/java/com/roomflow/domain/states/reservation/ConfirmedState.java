package com.roomflow.domain.states.reservation;

import com.roomflow.domain.exceptions.InvalidStateTransitionException;

public class ConfirmedState implements ReservationState {

    @Override public void onCheckIn(ReservationStateContext ctx) { ctx.setState(new CheckedInState()); }
    @Override public void onCancel(ReservationStateContext ctx)  { ctx.setState(new CancelledState()); }

    @Override public void onConfirm(ReservationStateContext ctx) {
        throw new InvalidStateTransitionException("Reservation is already Confirmed.");
    }
    @Override public void onCheckOut(ReservationStateContext ctx) {
        throw new InvalidStateTransitionException("Reservation is not in CheckedIn state.");
    }
    @Override public String getStateName() { return "Confirmed"; }
}
