package com.roomflow.application.dto;

import com.roomflow.domain.entities.Room;
import java.time.LocalDate;

/**
 * Application-layer DTO combining a room's physical state with its
 * calendar reservation status.
 *
 * WHY DTO? Presentation needs room + reservation info together.
 * We do NOT want presentation to call two separate use cases and join
 * data itself — that would push query logic into the view layer.
 * This DTO is assembled in the application layer and handed to presentation.
 *
 * Clean Architecture: DTO lives in application layer.
 * Presentation depends on this DTO — not on domain entities directly for display.
 */
public class RoomSummaryDTO {

    private final Room      room;
    private final int       activeReservationCount;
    private final LocalDate nextReservationDate;   // null if no future reservations

    public RoomSummaryDTO(Room room, int activeReservationCount, LocalDate nextReservationDate) {
        this.room                   = room;
        this.activeReservationCount = activeReservationCount;
        this.nextReservationDate    = nextReservationDate;
    }

    public Room      getRoom()                   { return room;                   }
    public int       getActiveReservationCount() { return activeReservationCount; }
    public LocalDate getNextReservationDate()    { return nextReservationDate;    }

    /** Human-readable reservation status for display. */
    public String getReservationStatus() {
        if (activeReservationCount == 0) return "None";
        if (nextReservationDate != null)
            return activeReservationCount + " (" + nextReservationDate + ")";
        return String.valueOf(activeReservationCount);
    }
}
