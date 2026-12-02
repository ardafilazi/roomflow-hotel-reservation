package com.roomflow.application.ports.output;

/**
 * Output Port: notification simulation.
 * ISP: only sendNotification — no data retrieval or persistence methods.
 * ConsoleNotificationService implements this in infrastructure.
 *
 * The Observer pattern (NotificationListener) uses this port internally
 * to dispatch messages. The use cases never call this directly —
 * they publish events, and NotificationListener reacts.
 */
public interface NotificationPort {
    void sendNotification(String recipientEmail, String subject, String body);
}
