package com.roomflow.application.ports.input;

import com.roomflow.domain.entities.Guest;
import com.roomflow.domain.entities.Room;
import com.roomflow.domain.valueobjects.Money;
import com.roomflow.domain.valueobjects.RoomType;

/**
 * Input Port — ManageRoomUseCase (MANAGER role only).
 *
 * Covers administrative room operations: adding and removing rooms.
 * Separated from RoomStateUseCase because these are manager-level responsibilities.
 *
 * ISP: receptionist consoles never depend on this interface.
 */
public interface ManageRoomUseCase {
    Room addRoom(String roomNumber, RoomType type, int capacity, Money dailyRate, Guest actor);
    void removeRoom(String roomNumber, Guest actor);
}
