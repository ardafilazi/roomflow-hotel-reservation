package com.roomflow.domain.policies;

import com.roomflow.domain.valueobjects.DateRange;

/**
 * Non-refundable cancellation: never permitted once confirmed.
 * Demonstrates LSP — fully substitutable for FlexiblePolicy wherever
 * CancellationPolicy is expected, with consistent contract behavior.
 */
public class NonRefundablePolicy implements CancellationPolicy {

    @Override
    public boolean isCancellable(DateRange dateRange, java.time.LocalDateTime cancellationTime) {
        return false;
    }

    @Override
    public String getPolicyName() {
        return "Non-Refundable";
    }

    @Override
    public String getRejectionReason() {
        return "Non-refundable reservations cannot be cancelled under any circumstances.";
    }
}
