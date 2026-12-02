package com.roomflow.domain.pricing;

import com.roomflow.domain.valueobjects.Money;

/** No discount applied — for guests with NONE loyalty tier. */
public class NoDiscount implements DiscountStrategy {
    @Override public Money applyDiscount(Money base) { return base; }
    @Override public String getStrategyName()        { return "No Discount"; }
}
