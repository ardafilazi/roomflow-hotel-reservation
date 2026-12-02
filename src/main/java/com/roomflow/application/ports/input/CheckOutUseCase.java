package com.roomflow.application.ports.input;

import com.roomflow.domain.entities.Bill;
import com.roomflow.domain.entities.Guest;

/** Transitions reservation to CheckedOut, calculates Bill, transitions room to Cleaning. */
public interface CheckOutUseCase {
    Bill execute(String reservationId, Guest actor);
}
