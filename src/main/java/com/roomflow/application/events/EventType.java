package com.roomflow.application.events;

/**
 * All significant application events that trigger observer reactions.
 * Adding a new event type requires only adding an enum constant here.
 * No existing listener needs to be modified (OCP).
 */
public enum EventType {
    RESERVATION_CREATED,
    RESERVATION_CONFIRMED,
    RESERVATION_CANCELLED,
    CHECKED_IN,
    CHECKED_OUT,
    ROOM_STATE_CHANGED,
    USER_REGISTERED
}
