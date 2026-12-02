package com.roomflow.infrastructure.listeners;

import com.roomflow.application.events.ReservationEvent;
import com.roomflow.application.events.ReservationEventListener;
import com.roomflow.application.ports.output.NotificationPort;

/**
 * Observer: converts events into guest notifications via NotificationPort.
 * Chain: UseCase → Publisher → NotificationListener → NotificationPort
 * Use cases never touch NotificationPort directly.
 */
public class NotificationListener implements ReservationEventListener {

    private final NotificationPort notificationPort;

    public NotificationListener(NotificationPort notificationPort) {
        this.notificationPort = notificationPort;
    }

    @Override
    public void onEvent(ReservationEvent event) {
        // Room state changes are operational events — guests are not notified.
        // Only audit log receives these events.
        if (event.getType() == com.roomflow.application.events.EventType.ROOM_STATE_CHANGED) return;
        if (event.getRecipientEmail() == null) return;
        String subject = buildSubject(event);
        String body    = buildBody(event);
        notificationPort.sendNotification(event.getRecipientEmail(), subject, body);
    }

    private String buildSubject(ReservationEvent event) {
        return switch (event.getType()) {
            case RESERVATION_CREATED   -> "Your reservation is confirmed!";
            case RESERVATION_CANCELLED -> "Your reservation has been cancelled.";
            case CHECKED_IN            -> "Welcome! Check-in complete.";
            case CHECKED_OUT           -> "Thank you for your stay!";
            default                    -> "RoomFlow notification";
        };
    }

    private String buildBody(ReservationEvent event) {
        return event.getDetails() + " [Reservation ID: " + event.getReservationId() + "]";
    }
}
