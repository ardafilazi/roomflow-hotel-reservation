package com.roomflow.domain.states.room;

/**
 * State Pattern — RoomState interface.
 *
 * Each concrete state encapsulates which transitions are valid from that state.
 * The Room entity (context) delegates all state-dependent behavior here.
 * Invalid transitions throw InvalidStateTransitionException — no silent failures.
 *
 * WHY STATE PATTERN instead of enum + if/else?
 * Adding a new room state (e.g. "Renovation") requires only a new class.
 * No service or use case needs to be modified — OCP satisfied.
 */
public interface RoomState {

    /** Called when a reservation is made for this room. */
    void onReserve(RoomStateContext context);

    /** Called when a guest checks in. */
    void onCheckIn(RoomStateContext context);

    /** Called when a guest checks out — room moves to Cleaning. */
    void onCheckOut(RoomStateContext context);

    /** Called when housekeeping finishes — room returns to Available. */
    void onCleaningComplete(RoomStateContext context);

    /** Called when the room is placed under maintenance. */
    void onMaintenance(RoomStateContext context);

    /** Called when maintenance work is completed. */
    void onMaintenanceComplete(RoomStateContext context);

    /** Called when a reservation for this room is cancelled. */
    void onCancel(RoomStateContext context);

    /**
     * Returns true if this state blocks the room from appearing in availability searches.
     * Cleaning and Maintenance block searches; Available, Reserved, Occupied do not.
     * This keeps availability logic inside the State Pattern — no string comparisons needed.
     */
    boolean blocksReservationSearch();

    /** Human-readable name of this state. */
    String getStateName();
}
