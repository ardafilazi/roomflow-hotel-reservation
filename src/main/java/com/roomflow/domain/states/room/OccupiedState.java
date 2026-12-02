package com.roomflow.domain.states.room;

import com.roomflow.domain.exceptions.InvalidStateTransitionException;

public class OccupiedState implements RoomState {

    @Override public void onCheckOut(RoomStateContext ctx) { ctx.setState(new CleaningState()); }

    @Override public void onMaintenance(RoomStateContext ctx) {
        throw new InvalidStateTransitionException(
            "Cannot place an Occupied room under Maintenance. Guest must check out first.");
    }
    @Override public void onReserve(RoomStateContext ctx) {
        throw new InvalidStateTransitionException("Room is Occupied.");
    }
    @Override public void onCheckIn(RoomStateContext ctx) {
        throw new InvalidStateTransitionException("Room is already Occupied.");
    }
    @Override public void onCleaningComplete(RoomStateContext ctx) {
        throw new InvalidStateTransitionException("Room is not in Cleaning state.");
    }
    @Override public void onMaintenanceComplete(RoomStateContext ctx) {
        throw new InvalidStateTransitionException("Room is not under Maintenance.");
    }
    @Override public void onCancel(RoomStateContext ctx) {
        throw new InvalidStateTransitionException("Cannot cancel an Occupied room.");
    }

    @Override public boolean blocksReservationSearch() { return false; }
    @Override public String getStateName() { return "Occupied"; }
}
