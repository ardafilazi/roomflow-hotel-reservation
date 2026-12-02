package com.roomflow.domain.states.room;

import com.roomflow.domain.exceptions.InvalidStateTransitionException;

public class MaintenanceState implements RoomState {

    @Override public void onMaintenanceComplete(RoomStateContext ctx) { ctx.setState(new AvailableState()); }

    @Override public void onReserve(RoomStateContext ctx) {
        throw new InvalidStateTransitionException("Room is under Maintenance.");
    }
    @Override public void onCheckIn(RoomStateContext ctx) {
        throw new InvalidStateTransitionException("Room is under Maintenance.");
    }
    @Override public void onCheckOut(RoomStateContext ctx) {
        throw new InvalidStateTransitionException("Room is not Occupied.");
    }
    @Override public void onCleaningComplete(RoomStateContext ctx) {
        throw new InvalidStateTransitionException("Room is not in Cleaning state.");
    }
    @Override public void onMaintenance(RoomStateContext ctx) {
        throw new InvalidStateTransitionException("Room is already under Maintenance.");
    }
    @Override public void onCancel(RoomStateContext ctx) {
        throw new InvalidStateTransitionException("No active reservation to cancel.");
    }

    @Override public boolean blocksReservationSearch() { return true; }
    @Override public String getStateName() { return "Maintenance"; }
}
