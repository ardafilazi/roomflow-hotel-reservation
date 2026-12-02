package com.roomflow.domain.states.reservation;

/**
 * State Pattern — ReservationState interface.
 * Mirrors the design of RoomState: each concrete state knows which
 * transitions it permits and rejects invalid ones immediately.
 */
public interface ReservationState {
    void onConfirm(ReservationStateContext ctx);
    void onCheckIn(ReservationStateContext ctx);
    void onCheckOut(ReservationStateContext ctx);
    void onCancel(ReservationStateContext ctx);
    String getStateName();
}
