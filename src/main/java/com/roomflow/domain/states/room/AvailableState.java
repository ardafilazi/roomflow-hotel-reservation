package com.roomflow.domain.states.room;

import com.roomflow.domain.exceptions.InvalidStateTransitionException;

public class AvailableState implements RoomState {

    @Override public void onReserve(RoomStateContext ctx)  { ctx.setState(new ReservedState()); }
    @Override public void onMaintenance(RoomStateContext ctx) { ctx.setState(new MaintenanceState()); }
    @Override public void onCheckIn(RoomStateContext ctx)  { ctx.setState(new OccupiedState()); }

    @Override public void onCheckOut(RoomStateContext ctx) {
        throw new InvalidStateTransitionException("Room is not Occupied.");
    }
    @Override public void onCleaningComplete(RoomStateContext ctx) {
        throw new InvalidStateTransitionException("Room is not in Cleaning state.");
    }
    @Override public void onMaintenanceComplete(RoomStateContext ctx) {
        throw new InvalidStateTransitionException("Room is not under Maintenance.");
    }
    @Override public void onCancel(RoomStateContext ctx) {
        throw new InvalidStateTransitionException("Room is already Available; nothing to cancel.");
    }

    @Override public boolean blocksReservationSearch() { return false; }
    @Override public String getStateName() { return "Available"; }
}
