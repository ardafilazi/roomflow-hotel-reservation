package com.roomflow.application.usecases;

import com.roomflow.application.events.*;
import com.roomflow.application.ports.input.ManageRoomUseCase;
import com.roomflow.application.ports.output.ReservationRepository;
import com.roomflow.application.ports.output.RoomRepository;
import com.roomflow.application.services.AuthorizationService;
import com.roomflow.domain.entities.Guest;
import com.roomflow.domain.entities.Room;
import com.roomflow.domain.exceptions.ReservationException;
import com.roomflow.domain.valueobjects.Money;
import com.roomflow.domain.valueobjects.Role;
import com.roomflow.domain.valueobjects.RoomType;

public class ManageRoomUseCaseImpl implements ManageRoomUseCase {

    private final RoomRepository            roomRepository;
    private final ReservationRepository     reservationRepository;
    private final ReservationEventPublisher eventPublisher;
    private final AuthorizationService      authorizationService;

    public ManageRoomUseCaseImpl(RoomRepository roomRepository,
                                  ReservationRepository reservationRepository,
                                  ReservationEventPublisher eventPublisher,
                                  AuthorizationService authorizationService) {
        this.roomRepository        = roomRepository;
        this.reservationRepository = reservationRepository;
        this.eventPublisher        = eventPublisher;
        this.authorizationService  = authorizationService;
    }

    @Override
    public Room addRoom(String roomNumber, RoomType type, int capacity, Money dailyRate, Guest actor) {
        authorizationService.requireRole(actor, Role.MANAGER);
        if (roomRepository.existsByRoomNumber(roomNumber))
            throw new ReservationException("Room " + roomNumber + " already exists.");

        Room room = new Room(roomNumber, type, capacity, dailyRate);
        roomRepository.save(room);

        eventPublisher.publish(new ReservationEvent(
            EventType.ROOM_STATE_CHANGED,
            "N/A",
            actor.getId(),
            null,
            "Room " + roomNumber + " [" + type + "] added to system by manager " + actor.getId()
        ));

        return room;
    }

    @Override
    public void removeRoom(String roomNumber, Guest actor) {
        authorizationService.requireRole(actor, Role.MANAGER);
        roomRepository.findByRoomNumber(roomNumber)
            .orElseThrow(() -> new ReservationException("Room not found: " + roomNumber));

        boolean hasActive = reservationRepository.findByRoomNumber(roomNumber).stream()
            .anyMatch(r -> r.getStateName().equals("Pending")
                       || r.getStateName().equals("Confirmed")
                       || r.getStateName().equals("CheckedIn"));
        if (hasActive)
            throw new ReservationException("Cannot remove room with active reservations.");

        roomRepository.delete(roomNumber);

        eventPublisher.publish(new ReservationEvent(
            EventType.ROOM_STATE_CHANGED,
            "N/A",
            actor.getId(),
            null,
            "Room " + roomNumber + " removed from system by manager " + actor.getId()
        ));
    }
}
