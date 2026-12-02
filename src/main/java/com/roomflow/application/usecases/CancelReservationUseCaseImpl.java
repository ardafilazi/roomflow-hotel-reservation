package com.roomflow.application.usecases;

import com.roomflow.application.events.*;
import com.roomflow.application.ports.input.CancelReservationUseCase;
import com.roomflow.application.ports.output.ReservationRepository;
import com.roomflow.domain.entities.Reservation;
import com.roomflow.domain.exceptions.ReservationException;

public class CancelReservationUseCaseImpl implements CancelReservationUseCase {

    private final ReservationRepository reservationRepository;
    private final ReservationEventPublisher eventPublisher;

    public CancelReservationUseCaseImpl(ReservationRepository reservationRepository,
                                         ReservationEventPublisher eventPublisher) {
        this.reservationRepository = reservationRepository;
        this.eventPublisher        = eventPublisher;
    }

    @Override
    public Reservation execute(String reservationId, String requestingUserId) {
        Reservation reservation = reservationRepository.findById(reservationId)
            .orElseThrow(() -> new ReservationException("Reservation not found: " + reservationId));

        // Owner check: guests can only cancel their own reservations
        if (!reservation.getGuest().getId().equals(requestingUserId)) {
            throw new com.roomflow.domain.exceptions.AuthorizationException(
                "You can only cancel your own reservations.");
        }

        if (!reservation.isCancellableAt(java.time.LocalDateTime.now())) {
            throw new ReservationException(
                reservation.getCancellationPolicy().getRejectionReason());
        }

        reservation.cancel();

        reservationRepository.save(reservation);
        // No room state change needed — date-based model: room was never physically Reserved

        eventPublisher.publish(new ReservationEvent(
            EventType.RESERVATION_CANCELLED,
            reservation.getId(),
            requestingUserId,
            reservation.getGuest().getEmail(),
            "Reservation cancelled for room " + reservation.getRoom().getRoomNumber()
        ));

        return reservation;
    }
}
