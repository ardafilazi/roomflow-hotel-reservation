package com.roomflow.domain.states.room;

import com.roomflow.domain.exceptions.InvalidStateTransitionException;

public class ReservedState implements RoomState {

    @Override public void onCheckIn(RoomStateContext ctx) { ctx.setState(new OccupiedState()); }
    @Override public void onCancel(RoomStateContext ctx)  { ctx.setState(new AvailableState()); }

    @Override public void onReserve(RoomStateContext ctx) {
        throw new InvalidStateTransitionException("Room is already Reserved.");
    }
    @Override public void onCheckOut(RoomStateContext ctx) {
        throw new InvalidStateTransitionException("Room is Reserved, not Occupied.");
    }
    @Override public void onCleaningComplete(RoomStateContext ctx) {
        throw new InvalidStateTransitionException("Room is not in Cleaning state.");
    }
    @Override public void onMaintenance(RoomStateContext ctx) {
        throw new InvalidStateTransitionException("Cannot place a Reserved room under Maintenance.");
    }
    @Override public void onMaintenanceComplete(RoomStateContext ctx) {
        throw new InvalidStateTransitionException("Room is not under Maintenance.");
    }

    @Override public boolean blocksReservationSearch() { return false; }
    @Override public String getStateName() { return "Reserved"; }
}
