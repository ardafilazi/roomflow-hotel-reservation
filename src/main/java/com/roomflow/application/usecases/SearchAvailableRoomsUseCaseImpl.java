package com.roomflow.application.usecases;

import com.roomflow.application.ports.input.SearchAvailableRoomsUseCase;
import com.roomflow.application.ports.output.RoomRepository;
import com.roomflow.application.services.RoomAvailabilityService;
import com.roomflow.domain.entities.Room;
import com.roomflow.domain.valueobjects.DateRange;
import com.roomflow.domain.valueobjects.RoomType;
import java.util.List;

public class SearchAvailableRoomsUseCaseImpl implements SearchAvailableRoomsUseCase {
    private final RoomAvailabilityService availabilityService;
    private final RoomRepository          roomRepository;

    public SearchAvailableRoomsUseCaseImpl(RoomAvailabilityService availabilityService, RoomRepository roomRepository) {
        this.availabilityService = availabilityService;
        this.roomRepository      = roomRepository;
    }

    @Override public List<Room> execute(DateRange dateRange, RoomType roomType) { return availabilityService.findAvailableRooms(dateRange, roomType); }
    @Override public List<Room> getAllRooms() { return roomRepository.findAll(); }
}
