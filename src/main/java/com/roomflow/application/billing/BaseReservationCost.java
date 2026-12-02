package com.roomflow.application.billing;

import com.roomflow.domain.valueobjects.Money;

/**
 * Decorator Pattern — Concrete Component (leaf node).
 *
 * Holds the pre-calculated base amount from Strategy-based pricing.
 * All decorators wrap this (or another decorator) and add their cost on top.
 *
 * BillingService constructs the chain:
 *   new BreakfastDecorator(new SpaDecorator(new BaseReservationCost(baseAmount)))
 */
public class BaseReservationCost implements ReservationCostComponent {

    private final Money baseAmount;

    public BaseReservationCost(Money baseAmount) {
        this.baseAmount = baseAmount;
    }

    @Override
    public Money calculateTotal() {
        return baseAmount;
    }

    @Override
    public String getDescription() {
        return "Base room charge: " + baseAmount;
    }
}
