package com.roomflow.application.events;

/**
 * Observer Pattern — ReservationEventListener.
 *
 * WHY OBSERVER instead of direct calls inside use cases?
 * CheckInUseCaseImpl should not know about audit log structure.
 * ReservationService should not know about email notification templates.
 * Each listener is an independent unit of secondary behavior.
 *
 * Adding a new reaction (e.g. SMS simulation, reporting listener) requires:
 * 1. Implement this interface.
 * 2. Register in Main.java.
 * Zero changes to existing use cases — OCP satisfied.
 */
public interface ReservationEventListener {
    void onEvent(ReservationEvent event);
}
