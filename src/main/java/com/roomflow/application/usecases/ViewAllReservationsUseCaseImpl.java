package com.roomflow.application.usecases;

import com.roomflow.application.ports.input.ViewAllReservationsUseCase;
import com.roomflow.application.services.AuthorizationService;
import com.roomflow.application.services.ReservationQueryService;
import com.roomflow.domain.entities.Guest;
import com.roomflow.domain.entities.Reservation;
import com.roomflow.domain.valueobjects.Role;

import java.util.List;
import java.util.stream.Collectors;

public class ViewAllReservationsUseCaseImpl implements ViewAllReservationsUseCase {

    private final ReservationQueryService queryService;
    private final AuthorizationService    authorizationService;

    public ViewAllReservationsUseCaseImpl(ReservationQueryService queryService,
                                           AuthorizationService authorizationService) {
        this.queryService         = queryService;
        this.authorizationService = authorizationService;
    }

    @Override
    public List<Reservation> getAll(Guest actor) {
        authorizationService.requireRole(actor, Role.RECEPTIONIST);
        return queryService.getAllReservations();
    }

    @Override
    public List<Reservation> getActive(Guest actor) {
        authorizationService.requireRole(actor, Role.RECEPTIONIST);
        return queryService.getAllReservations().stream()
            .filter(r -> r.getStateName().equals("Confirmed")
                      || r.getStateName().equals("CheckedIn"))
            .collect(Collectors.toList());
    }
}
