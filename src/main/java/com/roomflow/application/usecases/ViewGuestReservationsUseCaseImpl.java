package com.roomflow.application.usecases;

import com.roomflow.application.ports.input.ViewGuestReservationsUseCase;
import com.roomflow.application.services.ReservationQueryService;
import com.roomflow.domain.entities.Reservation;
import java.util.List;

public class ViewGuestReservationsUseCaseImpl implements ViewGuestReservationsUseCase {
    private final ReservationQueryService queryService;
    public ViewGuestReservationsUseCaseImpl(ReservationQueryService queryService) { this.queryService = queryService; }
    @Override public List<Reservation> getActiveReservations(String guestId) { return queryService.getActiveReservationsForGuest(guestId); }
    @Override public List<Reservation> getAllReservations(String guestId)    { return queryService.getAllReservationsForGuest(guestId); }
}
