package com.roomflow.application.ports.input;

import com.roomflow.domain.entities.Room;
import java.util.List;

/** Input Port: receptionist/manager room status board. */
public interface ViewRoomStatusUseCase {
    List<Room> getAllRooms();
    List<Room> getRoomsByState(String stateName);
}
