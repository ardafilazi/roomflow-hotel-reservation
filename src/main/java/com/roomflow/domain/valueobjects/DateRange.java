package com.roomflow.domain.valueobjects;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Value object representing an inclusive check-in / exclusive check-out date range.
 * Immutable. Validates that checkOut is strictly after checkIn.
 */
public final class DateRange {

    private final LocalDate checkIn;
    private final LocalDate checkOut;

    public DateRange(LocalDate checkIn, LocalDate checkOut) {
        if (checkIn == null || checkOut == null)
            throw new IllegalArgumentException("Dates cannot be null");
        if (!checkOut.isAfter(checkIn))
            throw new IllegalArgumentException("Check-out must be strictly after check-in");
        this.checkIn  = checkIn;
        this.checkOut = checkOut;
    }

    public LocalDate getCheckIn()  { return checkIn;  }
    public LocalDate getCheckOut() { return checkOut; }

    /** Number of nights (days between checkIn and checkOut). */
    public int getNights() {
        return (int) ChronoUnit.DAYS.between(checkIn, checkOut);
    }

    /**
     * Returns true if this range overlaps with the given range.
     * Two ranges overlap when one starts before the other ends and vice versa.
     */
    public boolean overlaps(DateRange other) {
        return this.checkIn.isBefore(other.checkOut)
            && other.checkIn.isBefore(this.checkOut);
    }

    @Override
    public String toString() {
        return checkIn + " → " + checkOut + " (" + getNights() + " nights)";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DateRange)) return false;
        DateRange d = (DateRange) o;
        return checkIn.equals(d.checkIn) && checkOut.equals(d.checkOut);
    }

    @Override
    public int hashCode() {
        return 31 * checkIn.hashCode() + checkOut.hashCode();
    }
}
