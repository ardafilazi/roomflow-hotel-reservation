package com.roomflow.domain.entities;

import com.roomflow.domain.policies.CancellationPolicy;
import com.roomflow.domain.states.reservation.ReservationState;
import com.roomflow.domain.states.reservation.ReservationStateContext;
import com.roomflow.domain.states.reservation.ReservationStateFactory;
import com.roomflow.domain.valueobjects.DateRange;
import com.roomflow.domain.valueobjects.ServiceType;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Central domain entity — most business operations revolve around it.
 *
 * STATE PATTERN context: delegates all lifecycle transitions to the current
 * ReservationState. The entity itself holds no conditional logic.
 *
 * BUILDER PATTERN target: constructed exclusively through ReservationBuilder
 * to ensure all mandatory fields are present and valid before the object exists.
 *
 * CANCELLATION STRATEGY: stores its CancellationPolicy at creation time.
 * CancelReservationUseCaseImpl consults the policy before calling cancel().
 */
public class Reservation implements ReservationStateContext {

    private final String             id;
    private final Guest              guest;
    private final Room               room;
    private final DateRange          dateRange;
    private final int                guestCount;
    private final CancellationPolicy cancellationPolicy;
    private final List<ServiceType>  services;
    private final LocalDateTime      createdAt;
    private ReservationState         currentState;
    private Bill                     bill; // set at check-out

    /** Package-private — only ReservationBuilder may create instances. */
    Reservation(String id, Guest guest, Room room, DateRange dateRange,
                int guestCount, CancellationPolicy cancellationPolicy,
                List<ServiceType> services) {
        this.id                 = id;
        this.guest              = guest;
        this.room               = room;
        this.dateRange          = dateRange;
        this.guestCount         = guestCount;
        this.cancellationPolicy = cancellationPolicy;
        this.services           = new ArrayList<>(services);
        this.createdAt          = LocalDateTime.now();
        this.currentState       = ReservationStateFactory.pending();
    }

    // ── State Pattern delegation ──────────────────────────────────────────────

    public void confirm()   { currentState.onConfirm(this);   }
    public void checkIn()   { currentState.onCheckIn(this);   }
    public void checkOut()  { currentState.onCheckOut(this);  }
    public void cancel()    { currentState.onCancel(this);     }

    @Override
    public void setState(ReservationState newState) {
        this.currentState = newState;
    }

    // ── Business queries ──────────────────────────────────────────────────────

    public boolean isCancellable() {
        return isCancellableAt(java.time.LocalDateTime.now());
    }

    /**
     * Testable version — cancellation time injected from application layer.
     * Unit tests can pass a fixed LocalDateTime without touching the system clock.
     */
    public boolean isCancellableAt(java.time.LocalDateTime cancellationTime) {
        return cancellationPolicy.isCancellable(dateRange, cancellationTime);
    }

    public boolean isActive() {
        String s = currentState.getStateName();
        return s.equals("Confirmed") || s.equals("CheckedIn");
    }

    public void setBill(Bill bill) { this.bill = bill; }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String             getId()                 { return id;                 }
    public Guest              getGuest()              { return guest;              }
    public Room               getRoom()               { return room;               }
    public DateRange          getDateRange()          { return dateRange;          }
    public int                getGuestCount()         { return guestCount;         }
    public CancellationPolicy getCancellationPolicy() { return cancellationPolicy; }
    public List<ServiceType>  getServices()           { return Collections.unmodifiableList(services); }
    public LocalDateTime      getCreatedAt()          { return createdAt;          }
    public String             getStateName()          { return currentState.getStateName(); }
    public ReservationState   getCurrentState()       { return currentState;       }
    public Bill               getBill()               { return bill;               }

    @Override
    public String toString() {
        return String.format("Reservation[%s] Room:%s Guest:%s %s State:%s Policy:%s",
            id, room.getRoomNumber(), guest.getFullName(), dateRange,
            currentState.getStateName(), cancellationPolicy.getPolicyName());
    }
}
