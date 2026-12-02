package com.roomflow.application.ports.input;

import com.roomflow.domain.entities.Reservation;
import com.roomflow.application.usecases.commands.MakeReservationCommand;

/**
 * Input Port — MakeReservationUseCase.
 *
 * Uses MakeReservationCommand because this operation has 6+ parameters.
 * Presentation constructs the command; use case impl consumes it.
 *
 * WHY USE CASE INTERFACES (not direct service calls from Presentation)?
 * Presentation talks to a contract, not an implementation.
 * Swapping the implementation (e.g. for testing) requires zero changes in Presentation.
 * This is the Dependency Inversion Principle applied at the layer boundary.
 */
public interface MakeReservationUseCase {
    Reservation execute(MakeReservationCommand command);
}
