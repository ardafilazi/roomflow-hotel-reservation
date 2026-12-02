package com.roomflow.domain.states.reservation;

import com.roomflow.domain.exceptions.InvalidStateTransitionException;

public class PendingState implements ReservationState {

    @Override public void onConfirm(ReservationStateContext ctx) { ctx.setState(new ConfirmedState()); }
    @Override public void onCancel(ReservationStateContext ctx)  { ctx.setState(new CancelledState()); }

    @Override public void onCheckIn(ReservationStateContext ctx) {
        throw new InvalidStateTransitionException("Reservation must be Confirmed before check-in.");
    }
    @Override public void onCheckOut(ReservationStateContext ctx) {
        throw new InvalidStateTransitionException("Reservation is not in CheckedIn state.");
    }
    @Override public String getStateName() { return "Pending"; }
}
