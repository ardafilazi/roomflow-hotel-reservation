package com.roomflow.domain.exceptions;

/**
 * Thrown when a state transition is attempted that is not permitted
 * from the entity's current state.
 * Examples: reserving an Occupied room, checking in a Cancelled reservation.
 */
public class InvalidStateTransitionException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public InvalidStateTransitionException(String message) {
        super(message);
    }
}
