package com.roomflow.application.events;

import java.time.LocalDateTime;

/**
 * Immutable event object passed to all registered listeners.
 * Contains enough context for audit logging and notification formatting.
 */
public class ReservationEvent {

    private final EventType     type;
    private final String        reservationId;
    private final String        performedBy;
    private final String        recipientEmail;
    private final String        details;
    private final LocalDateTime timestamp;

    public ReservationEvent(EventType type, String reservationId,
                            String performedBy, String recipientEmail, String details) {
        this.type           = type;
        this.reservationId  = reservationId;
        this.performedBy    = performedBy;
        this.recipientEmail = recipientEmail;
        this.details        = details;
        this.timestamp      = LocalDateTime.now();
    }

    public EventType     getType()           { return type;           }
    public String        getReservationId()  { return reservationId;  }
    public String        getPerformedBy()    { return performedBy;    }
    public String        getRecipientEmail() { return recipientEmail; }
    public String        getDetails()        { return details;        }
    public LocalDateTime getTimestamp()      { return timestamp;      }

    @Override
    public String toString() {
        return String.format("[%s] %s | Reservation: %s | By: %s | %s",
            timestamp, type, reservationId, performedBy, details);
    }
}
