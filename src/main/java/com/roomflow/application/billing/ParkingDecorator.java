package com.roomflow.application.billing;

import com.roomflow.domain.valueobjects.Money;
import com.roomflow.domain.valueobjects.ServiceType;

/** Adds parking charge per night. */
public class ParkingDecorator extends ServiceDecorator {

    private final int nights;

    public ParkingDecorator(ReservationCostComponent wrapped, int nights) {
        super(wrapped);
        this.nights = nights;
    }

    @Override
    protected Money getServiceCost() {
        return new Money(ServiceType.PARKING.getDailyPrice()).multiply(nights);
    }

    @Override
    protected String getServiceName() {
        return ServiceType.PARKING.getDisplayName();
    }
}
