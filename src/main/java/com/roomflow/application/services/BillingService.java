package com.roomflow.application.services;

import com.roomflow.application.billing.*;
import com.roomflow.domain.entities.Bill;
import com.roomflow.domain.entities.Reservation;
import com.roomflow.domain.pricing.*;
import com.roomflow.domain.valueobjects.Money;
import com.roomflow.domain.valueobjects.ServiceType;

/**
 * Application service responsible solely for bill calculation.
 *
 * SRP: BillingService only computes costs — it does not persist,
 *      notify, or transition states. Those are use case responsibilities.
 *
 * Pattern integration:
 * 1. RoomRateStrategy (Strategy) → computes base nightly rate
 * 2. DiscountStrategy (Strategy) → applies loyalty discount
 * 3. Decorator chain             → adds optional service charges
 *
 * This class orchestrates the three patterns but owns none of their logic.
 */
public class BillingService {

    private final LoyaltyService loyaltyService;

    public BillingService(LoyaltyService loyaltyService) {
        this.loyaltyService = loyaltyService;
    }

    /**
     * Calculates the full bill for a reservation at check-out time.
     *
     * Strategy selection: WeekendRateStrategy if stay includes any Fri/Sat nights;
     * WeekdayRateStrategy otherwise. This decision lives here, not in the use case.
     */
    public Bill calculateBill(Reservation reservation) {
        // 1. Select rate strategy (Strategy Pattern)
        RoomRateStrategy rateStrategy = selectRateStrategy(reservation);
        Money baseAmount = rateStrategy.calculateRate(
            reservation.getRoom(), reservation.getDateRange());

        // 2. Apply loyalty discount (Strategy Pattern)
        DiscountStrategy discountStrategy =
            loyaltyService.getDiscountStrategy(reservation.getGuest());
        Money discountedAmount = discountStrategy.applyDiscount(baseAmount);
        Money discountAmount   = baseAmount.subtract(discountedAmount);

        // 3. Build decorator chain for optional services (Decorator Pattern)
        int nights = reservation.getDateRange().getNights();
        ReservationCostComponent costComponent = new BaseReservationCost(discountedAmount);

        for (ServiceType service : reservation.getServices()) {
            costComponent = applyServiceDecorator(costComponent, service, nights);
        }

        Money serviceCharges = costComponent.calculateTotal().subtract(discountedAmount);

        return new Bill(
            reservation.getId(),
            baseAmount,
            serviceCharges,
            discountAmount,
            rateStrategy.getStrategyName(),
            discountStrategy.getStrategyName()
        );
    }

    private RoomRateStrategy selectRateStrategy(Reservation reservation) {
        // If any night falls on Fri or Sat, apply weekend strategy
        java.time.LocalDate cursor = reservation.getDateRange().getCheckIn();
        while (cursor.isBefore(reservation.getDateRange().getCheckOut())) {
            java.time.DayOfWeek day = cursor.getDayOfWeek();
            if (day == java.time.DayOfWeek.FRIDAY || day == java.time.DayOfWeek.SATURDAY) {
                return new WeekendRateStrategy();
            }
            cursor = cursor.plusDays(1);
        }
        return new WeekdayRateStrategy();
    }

    private ReservationCostComponent applyServiceDecorator(
            ReservationCostComponent component, ServiceType service, int nights) {
        switch (service) {
            case BREAKFAST: return new BreakfastDecorator(component, nights);
            case SPA:       return new SpaDecorator(component, nights);
            case PARKING:   return new ParkingDecorator(component, nights);
            default:        return component;
        }
    }
}
