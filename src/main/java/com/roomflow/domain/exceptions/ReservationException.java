package com.roomflow.domain.exceptions;

/** General reservation business rule violation (e.g. overlapping dates, policy rejection). */
public class ReservationException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public ReservationException(String message) {
        super(message);
    }
}
