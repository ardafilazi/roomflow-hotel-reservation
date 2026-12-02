package com.roomflow.application.usecases;

import com.roomflow.application.ports.input.ViewRoomStatusUseCase;
import com.roomflow.application.ports.output.RoomRepository;
import com.roomflow.domain.entities.Room;
import java.util.List;

public class ViewRoomStatusUseCaseImpl implements ViewRoomStatusUseCase {
    private final RoomRepository roomRepository;
    public ViewRoomStatusUseCaseImpl(RoomRepository roomRepository) { this.roomRepository = roomRepository; }
    @Override public List<Room> getAllRooms()                    { return roomRepository.findAll(); }
    @Override public List<Room> getRoomsByState(String stateName) { return roomRepository.findByState(stateName); }
}
