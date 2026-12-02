package com.roomflow.domain.states.room;

/**
 * Callback interface that state implementations use to change the Room's state.
 * Keeps the state classes decoupled from the concrete Room class.
 * Room implements this interface.
 */
public interface RoomStateContext {
    void setState(RoomState newState);
}
