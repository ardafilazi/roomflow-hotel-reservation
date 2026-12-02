package com.roomflow.infrastructure.notification;

import com.roomflow.application.ports.output.NotificationPort;

/**
 * Infrastructure adapter: simulates email notifications via console output.
 * Implements NotificationPort — used by NotificationListener, never by use cases.
 */
public class ConsoleNotificationAdapter implements NotificationPort {

    @Override
    public void sendNotification(String recipientEmail, String subject, String body) {
        System.out.println("\n📧 [EMAIL NOTIFICATION]");
        System.out.println("   To     : " + recipientEmail);
        System.out.println("   Subject: " + subject);
        System.out.println("   Body   : " + body);
    }
}
