package com.roomflow.application.ports.input;

import com.roomflow.domain.entities.Room;
import com.roomflow.domain.valueobjects.DateRange;
import com.roomflow.domain.valueobjects.RoomType;
import java.util.List;

/**
 * Input Port for room availability queries.
 * Presentation never touches RoomRepository directly — it calls this port.
 * ISP: focused solely on availability search, not room management.
 */
public interface SearchAvailableRoomsUseCase {
    List<Room> execute(DateRange dateRange, RoomType roomType);
    List<Room> getAllRooms();
}
