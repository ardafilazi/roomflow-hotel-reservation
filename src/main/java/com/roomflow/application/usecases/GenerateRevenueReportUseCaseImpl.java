package com.roomflow.application.usecases;

import com.roomflow.application.ports.input.GenerateRevenueReportUseCase;
import com.roomflow.application.services.AuthorizationService;
import com.roomflow.application.services.ReservationQueryService;
import com.roomflow.domain.entities.Guest;
import com.roomflow.domain.valueobjects.DateRange;
import com.roomflow.domain.valueobjects.Money;
import com.roomflow.domain.valueobjects.Role;

public class GenerateRevenueReportUseCaseImpl implements GenerateRevenueReportUseCase {

    private final ReservationQueryService queryService;
    private final AuthorizationService    authorizationService;

    public GenerateRevenueReportUseCaseImpl(ReservationQueryService queryService,
                                             AuthorizationService authorizationService) {
        this.queryService        = queryService;
        this.authorizationService = authorizationService;
    }

    @Override
    public Money execute(DateRange dateRange, Guest actor) {
        authorizationService.requireRole(actor, Role.MANAGER);
        // Revenue is recognized on the check-out date — the moment the bill is generated.
        // This prevents the same reservation from appearing in multiple reporting periods.
        return queryService.getAllReservations().stream()
            .filter(r -> r.getStateName().equals("CheckedOut") && r.getBill() != null)
            .filter(r -> {
                var checkoutDate = r.getDateRange().getCheckOut();
                return !checkoutDate.isBefore(dateRange.getCheckIn())
                    && checkoutDate.isBefore(dateRange.getCheckOut());
            })
            .map(r -> r.getBill().getTotalAmount())
            .reduce(Money.ZERO, Money::add);
    }
}
