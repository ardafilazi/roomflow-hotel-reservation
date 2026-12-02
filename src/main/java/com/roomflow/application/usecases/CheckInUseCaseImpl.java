package com.roomflow.application.usecases;

import com.roomflow.application.events.*;
import com.roomflow.application.ports.input.CheckInUseCase;
import com.roomflow.application.ports.output.ReservationRepository;
import com.roomflow.application.ports.output.RoomRepository;
import com.roomflow.application.services.AuthorizationService;
import com.roomflow.domain.entities.Guest;
import com.roomflow.domain.entities.Reservation;
import com.roomflow.domain.exceptions.ReservationException;
import com.roomflow.domain.valueobjects.Role;

public class CheckInUseCaseImpl implements CheckInUseCase {

    private final ReservationRepository     reservationRepository;
    private final RoomRepository            roomRepository;
    private final ReservationEventPublisher eventPublisher;
    private final AuthorizationService      authorizationService;

    public CheckInUseCaseImpl(ReservationRepository reservationRepository,
                               RoomRepository roomRepository,
                               ReservationEventPublisher eventPublisher,
                               AuthorizationService authorizationService) {
        this.reservationRepository = reservationRepository;
        this.roomRepository        = roomRepository;
        this.eventPublisher        = eventPublisher;
        this.authorizationService  = authorizationService;
    }

    @Override
    public Reservation execute(String reservationId, Guest actor) {
        authorizationService.requireRole(actor, Role.RECEPTIONIST);

        Reservation reservation = reservationRepository.findById(reservationId)
            .orElseThrow(() -> new ReservationException("Reservation not found: " + reservationId));

        // PRE-VALIDATION: validate both states before any mutation
        // This prevents partial state corruption if one transition fails
        if (!reservation.getStateName().equals("Confirmed")) {
            throw new ReservationException(
                "Only Confirmed reservations can be checked in. Current state: "
                + reservation.getStateName());
        }

        String roomState = reservation.getRoom().getStateName();
        if (!roomState.equals("Available") && !roomState.equals("Reserved")) {
            throw new ReservationException(
                "Room is not ready for check-in. Current state: " + roomState);
        }

        // Both validations passed — safe to transition
        reservation.checkIn();
        reservation.getRoom().checkIn();

        reservationRepository.save(reservation);
        roomRepository.save(reservation.getRoom());

        eventPublisher.publish(new ReservationEvent(
            EventType.CHECKED_IN,
            reservation.getId(),
            actor.getId(),
            reservation.getGuest().getEmail(),
            "Guest " + reservation.getGuest().getFullName()
                + " checked in to room " + reservation.getRoom().getRoomNumber()
        ));

        return reservation;
    }
}
