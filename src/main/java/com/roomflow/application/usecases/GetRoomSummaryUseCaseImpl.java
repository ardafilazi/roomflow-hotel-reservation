package com.roomflow.application.usecases;

import com.roomflow.application.dto.RoomSummaryDTO;
import com.roomflow.application.ports.input.GetRoomSummaryUseCase;
import com.roomflow.application.ports.output.ReservationRepository;
import com.roomflow.application.ports.output.RoomRepository;
import com.roomflow.application.services.AuthorizationService;
import com.roomflow.domain.entities.Guest;
import com.roomflow.domain.entities.Reservation;
import com.roomflow.domain.entities.Room;
import com.roomflow.domain.valueobjects.Role;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class GetRoomSummaryUseCaseImpl implements GetRoomSummaryUseCase {

    private final RoomRepository        roomRepository;
    private final ReservationRepository reservationRepository;
    private final AuthorizationService  authorizationService;

    public GetRoomSummaryUseCaseImpl(RoomRepository roomRepository,
                                      ReservationRepository reservationRepository,
                                      AuthorizationService authorizationService) {
        this.roomRepository        = roomRepository;
        this.reservationRepository = reservationRepository;
        this.authorizationService  = authorizationService;
    }

    @Override
    public List<RoomSummaryDTO> execute(Guest actor) {
        authorizationService.requireRole(actor, Role.RECEPTIONIST);

        return roomRepository.findAll().stream()
            .map(room -> buildSummary(room))
            .collect(Collectors.toList());
    }

    private RoomSummaryDTO buildSummary(Room room) {
        List<Reservation> active = reservationRepository
            .findByRoomNumber(room.getRoomNumber()).stream()
            .filter(r -> r.getStateName().equals("Confirmed")
                      || r.getStateName().equals("CheckedIn"))
            .collect(Collectors.toList());

        LocalDate nextDate = active.stream()
            .map(r -> r.getDateRange().getCheckIn())
            .filter(d -> !d.isBefore(LocalDate.now()))
            .min(Comparator.naturalOrder())
            .orElse(null);

        return new RoomSummaryDTO(room, active.size(), nextDate);
    }
}
