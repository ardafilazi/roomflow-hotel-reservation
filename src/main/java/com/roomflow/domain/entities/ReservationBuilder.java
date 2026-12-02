package com.roomflow.domain.entities;

import com.roomflow.domain.exceptions.ReservationException;
import com.roomflow.domain.policies.CancellationPolicy;
import com.roomflow.domain.valueobjects.DateRange;
import com.roomflow.domain.valueobjects.ServiceType;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Builder Pattern — ReservationBuilder.
 *
 * WHY BUILDER instead of a long constructor?
 * Reservation requires 6+ fields, some optional. A constructor with that many
 * parameters is fragile (wrong order = silent bugs) and unreadable.
 * Builder provides a fluent, self-documenting API and centralises validation.
 *
 * build() is the single gate through which every Reservation enters the system.
 * No partially-initialised reservation can exist.
 *
 * SOLID — SRP: construction and validation logic lives here, not in
 * ReservationService or a use case.
 */
public class ReservationBuilder {

    private String             id;
    private Guest              guest;
    private Room               room;
    private DateRange          dateRange;
    private int                guestCount;
    private CancellationPolicy cancellationPolicy;
    private final List<ServiceType> services = new ArrayList<>();

    public ReservationBuilder setGuest(Guest guest) {
        this.guest = guest;
        return this;
    }

    public ReservationBuilder setRoom(Room room) {
        this.room = room;
        return this;
    }

    public ReservationBuilder setDateRange(DateRange dateRange) {
        this.dateRange = dateRange;
        return this;
    }

    public ReservationBuilder setGuestCount(int guestCount) {
        this.guestCount = guestCount;
        return this;
    }

    public ReservationBuilder setCancellationPolicy(CancellationPolicy policy) {
        this.cancellationPolicy = policy;
        return this;
    }

    public ReservationBuilder addService(ServiceType service) {
        if (!services.contains(service)) services.add(service);
        return this;
    }

    /**
     * Validates all fields and constructs the Reservation.
     * Throws ReservationException if any constraint is violated.
     * The new Reservation is always initialised in PendingState.
     */
    public Reservation build() {
        if (guest == null)              throw new ReservationException("Guest is required.");
        if (room == null)               throw new ReservationException("Room is required.");
        if (dateRange == null)          throw new ReservationException("Date range is required.");
        if (cancellationPolicy == null) throw new ReservationException("Cancellation policy is required.");
        if (guestCount <= 0)            throw new ReservationException("Guest count must be at least 1.");
        if (guestCount > room.getCapacity())
            throw new ReservationException(
                String.format("Guest count (%d) exceeds room capacity (%d).",
                    guestCount, room.getCapacity()));

        String reservationId = (id != null) ? id
            : "RES-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        return new Reservation(reservationId, guest, room, dateRange,
                               guestCount, cancellationPolicy, services);
    }
}
