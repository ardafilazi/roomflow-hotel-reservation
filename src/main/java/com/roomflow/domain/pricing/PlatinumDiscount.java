package com.roomflow.domain.pricing;

import com.roomflow.domain.valueobjects.LoyaltyTier;
import com.roomflow.domain.valueobjects.Money;

/** 15% discount for PLATINUM tier guests. */
public class PlatinumDiscount implements DiscountStrategy {
    @Override public Money applyDiscount(Money base) {
        return base.multiply(1.0 - LoyaltyTier.PLATINUM.getDiscountRate());
    }
    @Override public String getStrategyName() { return "Platinum Loyalty Discount (15%)"; }
}
