package com.roomflow.application.billing;

import com.roomflow.domain.valueobjects.Money;
import com.roomflow.domain.valueobjects.ServiceType;

/**
 * Decorator Pattern — Abstract Decorator.
 *
 * Wraps a ReservationCostComponent and delegates calculateTotal() to it,
 * then adds its own service cost on top.
 *
 * LSP: Every ServiceDecorator is substitutable for ReservationCostComponent.
 */
public abstract class ServiceDecorator implements ReservationCostComponent {

    protected final ReservationCostComponent wrapped;

    protected ServiceDecorator(ReservationCostComponent wrapped) {
        this.wrapped = wrapped;
    }

    protected abstract Money getServiceCost();
    protected abstract String getServiceName();

    @Override
    public Money calculateTotal() {
        return wrapped.calculateTotal().add(getServiceCost());
    }

    @Override
    public String getDescription() {
        return wrapped.getDescription()
            + "\n  + " + getServiceName() + ": " + getServiceCost();
    }
}
