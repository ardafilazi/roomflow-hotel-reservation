package com.roomflow.application.usecases;

import com.roomflow.application.ports.input.GenerateOccupancyReportUseCase;
import com.roomflow.application.ports.output.RoomRepository;
import com.roomflow.application.services.AuthorizationService;
import com.roomflow.application.services.ReservationQueryService;
import com.roomflow.domain.entities.Guest;
import com.roomflow.domain.valueobjects.DateRange;
import com.roomflow.domain.valueobjects.Role;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class GenerateOccupancyReportUseCaseImpl implements GenerateOccupancyReportUseCase {

    private final ReservationQueryService queryService;
    private final RoomRepository          roomRepository;
    private final AuthorizationService    authorizationService;

    public GenerateOccupancyReportUseCaseImpl(ReservationQueryService queryService,
                                               RoomRepository roomRepository,
                                               AuthorizationService authorizationService) {
        this.queryService         = queryService;
        this.roomRepository       = roomRepository;
        this.authorizationService = authorizationService;
    }

    @Override
    public double execute(DateRange dateRange, Guest actor) {
        authorizationService.requireRole(actor, Role.MANAGER);

        int totalRooms = roomRepository.findAll().size();
        if (totalRooms == 0) return 0.0;

        long occupiedNights = queryService.getAllReservations().stream()
            .filter(r -> r.getStateName().equals("CheckedIn")
                      || r.getStateName().equals("CheckedOut"))
            .filter(r -> r.getDateRange().overlaps(dateRange))
            .mapToLong(r -> overlappingNights(r.getDateRange(), dateRange))
            .sum();

        long totalNights = (long) totalRooms * dateRange.getNights();
        return totalNights == 0 ? 0.0 : (occupiedNights * 100.0) / totalNights;
    }

    /**
     * Calculates only the nights that fall within both the reservation range
     * and the report range. Prevents occupancy from exceeding 100%.
     */
    private long overlappingNights(DateRange reservationRange, DateRange reportRange) {
        LocalDate start = reservationRange.getCheckIn().isAfter(reportRange.getCheckIn())
            ? reservationRange.getCheckIn()
            : reportRange.getCheckIn();

        LocalDate end = reservationRange.getCheckOut().isBefore(reportRange.getCheckOut())
            ? reservationRange.getCheckOut()
            : reportRange.getCheckOut();

        if (!end.isAfter(start)) return 0;
        return ChronoUnit.DAYS.between(start, end);
    }
}
