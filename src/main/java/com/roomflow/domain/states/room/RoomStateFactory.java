package com.roomflow.domain.states.room;

/**
 * Factory that provides the initial and named states for Room.
 * Concrete state classes are package-private; this is the only way
 * outside code can obtain a RoomState instance.
 *
 * WHY: Keeps the concrete state classes hidden while still allowing
 * Room (in domain.entities) to initialise with AvailableState.
 */
public final class RoomStateFactory {

    private RoomStateFactory() {}

    public static RoomState available()    { return new AvailableState();    }
    public static RoomState reserved()     { return new ReservedState();     }
    public static RoomState occupied()     { return new OccupiedState();     }
    public static RoomState cleaning()     { return new CleaningState();     }
    public static RoomState maintenance()  { return new MaintenanceState();  }
}
