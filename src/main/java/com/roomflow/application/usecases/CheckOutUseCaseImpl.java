package com.roomflow.application.usecases;

import com.roomflow.application.events.*;
import com.roomflow.application.ports.input.CheckOutUseCase;
import com.roomflow.application.ports.output.ReservationRepository;
import com.roomflow.application.ports.output.RoomRepository;
import com.roomflow.application.ports.output.UserRepository;
import com.roomflow.application.services.AuthorizationService;
import com.roomflow.application.services.BillingService;
import com.roomflow.domain.entities.Bill;
import com.roomflow.domain.entities.Guest;
import com.roomflow.domain.entities.Reservation;
import com.roomflow.domain.exceptions.ReservationException;
import com.roomflow.domain.valueobjects.Role;

public class CheckOutUseCaseImpl implements CheckOutUseCase {

    private final ReservationRepository     reservationRepository;
    private final RoomRepository            roomRepository;
    private final UserRepository            userRepository;
    private final BillingService            billingService;
    private final ReservationEventPublisher eventPublisher;
    private final AuthorizationService      authorizationService;

    public CheckOutUseCaseImpl(ReservationRepository reservationRepository,
                                RoomRepository roomRepository,
                                UserRepository userRepository,
                                BillingService billingService,
                                ReservationEventPublisher eventPublisher,
                                AuthorizationService authorizationService) {
        this.reservationRepository = reservationRepository;
        this.roomRepository        = roomRepository;
        this.userRepository        = userRepository;
        this.billingService        = billingService;
        this.eventPublisher        = eventPublisher;
        this.authorizationService  = authorizationService;
    }

    @Override
    public Bill execute(String reservationId, Guest actor) {
        authorizationService.requireRole(actor, Role.RECEPTIONIST);

        Reservation reservation = reservationRepository.findById(reservationId)
            .orElseThrow(() -> new ReservationException("Reservation not found: " + reservationId));

        // PRE-VALIDATION: validate both states before any mutation
        // Prevents partial state corruption if one transition fails
        if (!reservation.getStateName().equals("CheckedIn")) {
            throw new ReservationException(
                "Only CheckedIn reservations can be checked out. Current state: "
                + reservation.getStateName());
        }

        if (!reservation.getRoom().getStateName().equals("Occupied")) {
            throw new ReservationException(
                "Room must be Occupied before check-out. Current state: "
                + reservation.getRoom().getStateName());
        }

        // Both validations passed — calculate bill first, then transition
        Bill bill = billingService.calculateBill(reservation);

        reservation.checkOut();
        reservation.getRoom().checkOut();
        reservation.setBill(bill);
        reservation.getGuest().addSpending(bill.getTotalAmount());

        reservationRepository.save(reservation);
        roomRepository.save(reservation.getRoom());
        userRepository.save(reservation.getGuest());

        eventPublisher.publish(new ReservationEvent(
            EventType.CHECKED_OUT,
            reservation.getId(),
            actor.getId(),
            reservation.getGuest().getEmail(),
            "Guest " + reservation.getGuest().getFullName()
                + " checked out. Total: " + bill.getTotalAmount()
        ));

        return bill;
    }
}
