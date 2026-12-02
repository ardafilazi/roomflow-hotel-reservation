package com.roomflow.domain.pricing;

import com.roomflow.domain.valueobjects.LoyaltyTier;
import com.roomflow.domain.valueobjects.Money;

/** 10% discount for GOLD tier guests. */
public class GoldDiscount implements DiscountStrategy {
    @Override public Money applyDiscount(Money base) {
        return base.multiply(1.0 - LoyaltyTier.GOLD.getDiscountRate());
    }
    @Override public String getStrategyName() { return "Gold Loyalty Discount (10%)"; }
}
