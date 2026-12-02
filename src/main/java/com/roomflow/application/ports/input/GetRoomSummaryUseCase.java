package com.roomflow.application.ports.input;

import com.roomflow.application.dto.RoomSummaryDTO;
import com.roomflow.domain.entities.Guest;
import java.util.List;

/**
 * Input Port: returns rooms enriched with active reservation counts and next reservation date.
 * Used by staff consoles/panels to show a meaningful room status table.
 * Authorization: RECEPTIONIST or MANAGER role required.
 */
public interface GetRoomSummaryUseCase {
    List<RoomSummaryDTO> execute(Guest actor);
}
