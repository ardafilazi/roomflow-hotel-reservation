package com.roomflow.domain.exceptions;

/** Thrown when a user attempts an operation not permitted for their role. */
public class AuthorizationException extends RuntimeException {
    private static final long serialVersionUID = 1L;
    public AuthorizationException(String message) {
        super(message);
    }
}
