package com.roomflow.application.ports.input;

import com.roomflow.domain.entities.Reservation;
import java.util.List;

/** Input Port: guest's own reservation history. ISP — only what a guest needs. */
public interface ViewGuestReservationsUseCase {
    List<Reservation> getActiveReservations(String guestId);
    List<Reservation> getAllReservations(String guestId);
}
