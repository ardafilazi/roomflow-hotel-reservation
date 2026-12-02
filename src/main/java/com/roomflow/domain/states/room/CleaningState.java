package com.roomflow.domain.states.room;

import com.roomflow.domain.exceptions.InvalidStateTransitionException;

public class CleaningState implements RoomState {

    @Override public void onCleaningComplete(RoomStateContext ctx) { ctx.setState(new AvailableState()); }
    @Override public void onMaintenance(RoomStateContext ctx)      { ctx.setState(new MaintenanceState()); }

    @Override public void onReserve(RoomStateContext ctx) {
        throw new InvalidStateTransitionException("Room is being cleaned.");
    }
    @Override public void onCheckIn(RoomStateContext ctx) {
        throw new InvalidStateTransitionException("Room is being cleaned.");
    }
    @Override public void onCheckOut(RoomStateContext ctx) {
        throw new InvalidStateTransitionException("Room is not Occupied.");
    }
    @Override public void onMaintenanceComplete(RoomStateContext ctx) {
        throw new InvalidStateTransitionException("Room is not under Maintenance.");
    }
    @Override public void onCancel(RoomStateContext ctx) {
        throw new InvalidStateTransitionException("No active reservation to cancel.");
    }

    @Override public boolean blocksReservationSearch() { return true; }
    @Override public String getStateName() { return "Cleaning"; }
}
