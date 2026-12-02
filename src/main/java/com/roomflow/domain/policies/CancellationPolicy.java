package com.roomflow.domain.policies;

import com.roomflow.domain.valueobjects.DateRange;

/**
 * Strategy Pattern — CancellationPolicy.
 *
 * WHY STRATEGY here?
 * Cancellation behavior differs fundamentally between policy types.
 * Encoding this as if/else in CancelReservationUseCase would require
 * modifying that class every time a new policy is introduced — OCP violation.
 * Each policy is a self-contained, independently testable unit.
 */
public interface CancellationPolicy {
    /**
     * @param dateRange        the reservation's check-in / check-out range
     * @param cancellationTime the moment at which cancellation is requested
     *                         (passed from application layer — not generated inside the policy)
     */
    boolean isCancellable(DateRange dateRange, java.time.LocalDateTime cancellationTime);

    String getPolicyName();
    String getRejectionReason();
}
