package com.roomflow.domain.pricing;

import com.roomflow.domain.valueobjects.LoyaltyTier;
import com.roomflow.domain.valueobjects.Money;

/** 5% discount for SILVER tier guests. */
public class SilverDiscount implements DiscountStrategy {
    @Override public Money applyDiscount(Money base) {
        return base.multiply(1.0 - LoyaltyTier.SILVER.getDiscountRate());
    }
    @Override public String getStrategyName() { return "Silver Loyalty Discount (5%)"; }
}
