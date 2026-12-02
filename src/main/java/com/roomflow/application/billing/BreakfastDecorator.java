package com.roomflow.application.billing;

import com.roomflow.domain.valueobjects.Money;
import com.roomflow.domain.valueobjects.ServiceType;

/**
 * Adds breakfast charge per night to the reservation cost.
 * Price is sourced from ServiceType enum — single source of truth in the domain.
 */
public class BreakfastDecorator extends ServiceDecorator {

    private final int nights;

    public BreakfastDecorator(ReservationCostComponent wrapped, int nights) {
        super(wrapped);
        this.nights = nights;
    }

    @Override
    protected Money getServiceCost() {
        return new Money(ServiceType.BREAKFAST.getDailyPrice()).multiply(nights);
    }

    @Override
    protected String getServiceName() {
        return ServiceType.BREAKFAST.getDisplayName();
    }
}
