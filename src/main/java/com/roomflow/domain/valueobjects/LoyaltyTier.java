package com.roomflow.domain.valueobjects;

import java.math.BigDecimal;

/**
 * Loyalty tier assigned to a Guest based on total spending history.
 * Thresholds and discount rates are domain constants — they live here,
 * not in a service, because they are core business rules.
 */
public enum LoyaltyTier {
    NONE     (0,      0.00),
    SILVER   (5_000,  0.05),
    GOLD     (15_000, 0.10),
    PLATINUM (30_000, 0.15);

    private final double spendingThreshold;
    private final double discountRate;

    LoyaltyTier(double spendingThreshold, double discountRate) {
        this.spendingThreshold = spendingThreshold;
        this.discountRate      = discountRate;
    }

    public double getDiscountRate()      { return discountRate;      }
    public double getSpendingThreshold() { return spendingThreshold; }

    /**
     * Determines the tier for a given total spending amount.
     * Iterates in reverse so the highest qualifying tier is returned.
     */
    public static LoyaltyTier fromTotalSpending(Money totalSpending) {
        BigDecimal amount = totalSpending.getAmount();
        LoyaltyTier result = NONE;
        for (LoyaltyTier tier : values()) {
            if (amount.compareTo(BigDecimal.valueOf(tier.spendingThreshold)) >= 0) {
                result = tier;
            }
        }
        return result;
    }
}
