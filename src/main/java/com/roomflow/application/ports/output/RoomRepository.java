package com.roomflow.application.ports.output;

import com.roomflow.domain.entities.Room;
import java.util.List;
import java.util.Optional;

/** Output Port: room persistence. ISP — only room-specific operations. */
public interface RoomRepository {
    void          save(Room room);
    void          delete(String roomNumber);
    Optional<Room> findByRoomNumber(String roomNumber);
    List<Room>    findAll();
    List<Room>    findByState(String stateName);
    boolean       existsByRoomNumber(String roomNumber);
}
