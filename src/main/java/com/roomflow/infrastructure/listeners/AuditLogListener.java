package com.roomflow.infrastructure.listeners;

import com.roomflow.application.events.ReservationEvent;
import com.roomflow.application.events.ReservationEventListener;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Observer: records every event to an in-memory audit log.
 * SRP: only logging — knows nothing about notifications or business logic.
 */
public class AuditLogListener implements ReservationEventListener {

    private final List<String> log = new ArrayList<>();

    @Override
    public void onEvent(ReservationEvent event) {
        String entry = event.toString();
        log.add(entry);
        System.out.println("📋 [AUDIT] " + entry);
    }

    public List<String> getLog() {
        return Collections.unmodifiableList(log);
    }
}
