package com.roomflow.domain.pricing;

import com.roomflow.domain.valueobjects.Money;

/**
 * Strategy Pattern — DiscountStrategy.
 * Applied on top of the base rate calculated by RoomRateStrategy.
 * Each loyalty tier maps to one concrete implementation.
 * BillingService selects the correct strategy via LoyaltyService — it never
 * inspects the tier enum directly, satisfying OCP.
 */
public interface DiscountStrategy {
    Money applyDiscount(Money baseAmount);
    String getStrategyName();
}
