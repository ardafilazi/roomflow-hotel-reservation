package com.roomflow.application.services;

import com.roomflow.application.ports.output.ReservationRepository;
import com.roomflow.application.ports.output.RoomRepository;
import com.roomflow.domain.entities.Room;
import com.roomflow.domain.valueobjects.DateRange;
import com.roomflow.domain.valueobjects.RoomType;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Checks room availability for a given date range.
 * Used by SearchAvailableRoomsUseCaseImpl and reservation overlap validation.
 *
 * SRP: availability logic is here — not scattered across use cases.
 * DIP: depends on RoomRepository and ReservationRepository interfaces, not concretions.
 */
public class RoomAvailabilityService {

    private final RoomRepository        roomRepository;
    private final ReservationRepository reservationRepository;

    public RoomAvailabilityService(RoomRepository roomRepository,
                                   ReservationRepository reservationRepository) {
        this.roomRepository        = roomRepository;
        this.reservationRepository = reservationRepository;
    }

    public List<Room> findAvailableRooms(DateRange dateRange, RoomType roomType) {
        return roomRepository.findAll().stream()
            .filter(room -> roomType == null || room.getRoomType() == roomType)
            .filter(room -> !room.blocksReservationSearch())
            .filter(room -> !hasOverlappingReservation(room.getRoomNumber(), dateRange))
            .collect(Collectors.toList());
    }

    public boolean isRoomAvailableForDates(String roomNumber, DateRange dateRange) {
        return roomRepository.findByRoomNumber(roomNumber)
            .map(room -> !room.blocksReservationSearch()
                      && !hasOverlappingReservation(roomNumber, dateRange))
            .orElse(false);
    }

    private boolean hasOverlappingReservation(String roomNumber, DateRange dateRange) {
        return reservationRepository.findByRoomNumber(roomNumber).stream()
            .filter(r -> r.getStateName().equals("Confirmed")
                      || r.getStateName().equals("CheckedIn"))
            .anyMatch(r -> r.getDateRange().overlaps(dateRange));
    }
}
