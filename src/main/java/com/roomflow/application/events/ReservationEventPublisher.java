package com.roomflow.application.events;

import java.util.ArrayList;
import java.util.List;

/**
 * Observer Pattern — Subject/Publisher.
 *
 * Maintains the registry of ReservationEventListener instances.
 * Use cases call publish() after completing their primary operation.
 * The publisher forwards the event to every registered listener.
 *
 * SRP: this class has one responsibility — dispatching events.
 * It knows nothing about what the listeners do with the event.
 *
 * Registration happens exclusively in Main.java (Composition Root).
 */
public class ReservationEventPublisher {

    private final List<ReservationEventListener> listeners = new ArrayList<>();

    public void register(ReservationEventListener listener) {
        listeners.add(listener);
    }

    public void publish(ReservationEvent event) {
        for (ReservationEventListener listener : listeners) {
            listener.onEvent(event);
        }
    }
}
