package com.roomflow.application.usecases;

import com.roomflow.application.events.*;
import com.roomflow.application.ports.input.RoomStateUseCase;
import com.roomflow.application.ports.output.RoomRepository;
import com.roomflow.application.services.AuthorizationService;
import com.roomflow.domain.entities.Guest;
import com.roomflow.domain.entities.Room;
import com.roomflow.domain.exceptions.ReservationException;
import com.roomflow.domain.valueobjects.Role;

public class RoomStateUseCaseImpl implements RoomStateUseCase {

    private final RoomRepository        roomRepository;
    private final ReservationEventPublisher eventPublisher;
    private final AuthorizationService  authorizationService;

    public RoomStateUseCaseImpl(RoomRepository roomRepository,
                                 ReservationEventPublisher eventPublisher,
                                 AuthorizationService authorizationService) {
        this.roomRepository       = roomRepository;
        this.eventPublisher       = eventPublisher;
        this.authorizationService = authorizationService;
    }

    @Override
    public void markCleaningComplete(String roomNumber, Guest actor) {
        authorizationService.requireRole(actor, Role.RECEPTIONIST);
        Room room = getRoom(roomNumber);
        room.cleaningComplete();
        roomRepository.save(room);
        publishRoomEvent(room, "Cleaning complete — room is now Available", actor);
    }

    @Override
    public void placeUnderMaintenance(String roomNumber, Guest actor) {
        authorizationService.requireRole(actor, Role.RECEPTIONIST);
        Room room = getRoom(roomNumber);
        room.startMaintenance();
        roomRepository.save(room);
        publishRoomEvent(room, "Room placed under Maintenance", actor);
    }

    @Override
    public void completeMaintenance(String roomNumber, Guest actor) {
        authorizationService.requireRole(actor, Role.RECEPTIONIST);
        Room room = getRoom(roomNumber);
        room.maintenanceComplete();
        roomRepository.save(room);
        publishRoomEvent(room, "Maintenance complete — room is now Available", actor);
    }

    private Room getRoom(String roomNumber) {
        return roomRepository.findByRoomNumber(roomNumber)
            .orElseThrow(() -> new ReservationException("Room not found: " + roomNumber));
    }

    private void publishRoomEvent(Room room, String details, Guest actor) {
        eventPublisher.publish(new ReservationEvent(
            EventType.ROOM_STATE_CHANGED,
            "N/A",
            actor.getId(),
            null,
            "Room " + room.getRoomNumber() + " → " + room.getStateName() + ". " + details
        ));
    }
}
