package com.roomflow.domain.policies;

import com.roomflow.domain.valueobjects.DateRange;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Flexible cancellation: permitted if check-in is at least 24 hours away.
 * LSP demonstration: substituting this for NonRefundablePolicy in Reservation
 * does not alter the correctness of CancelReservationUseCaseImpl.
 */
public class FlexiblePolicy implements CancellationPolicy {

    private static final long MIN_HOURS_BEFORE_CHECKIN = 24;

    @Override
    public boolean isCancellable(DateRange dateRange, java.time.LocalDateTime cancellationTime) {
        java.time.LocalDateTime checkInDateTime = dateRange.getCheckIn().atStartOfDay();
        long hoursUntilCheckIn = java.time.temporal.ChronoUnit.HOURS.between(
            cancellationTime, checkInDateTime);
        return hoursUntilCheckIn >= MIN_HOURS_BEFORE_CHECKIN;
    }

    @Override public String getPolicyName()      { return "Flexible"; }
    @Override public String getRejectionReason() {
        return "Flexible policy requires cancellation at least 24 hours before check-in.";
    }
}
