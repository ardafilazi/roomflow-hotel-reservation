package com.roomflow.application.billing;

import com.roomflow.domain.valueobjects.Money;
import com.roomflow.domain.valueobjects.ServiceType;

/** Adds spa access charge per night. */
public class SpaDecorator extends ServiceDecorator {

    private final int nights;

    public SpaDecorator(ReservationCostComponent wrapped, int nights) {
        super(wrapped);
        this.nights = nights;
    }

    @Override
    protected Money getServiceCost() {
        return new Money(ServiceType.SPA.getDailyPrice()).multiply(nights);
    }

    @Override
    protected String getServiceName() {
        return ServiceType.SPA.getDisplayName();
    }
}
