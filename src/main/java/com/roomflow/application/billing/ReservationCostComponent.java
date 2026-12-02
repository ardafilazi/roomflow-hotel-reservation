package com.roomflow.application.billing;

import com.roomflow.domain.valueobjects.Money;

/**
 * Decorator Pattern — Component Interface.
 *
 * WHY DECORATOR instead of boolean flags (hasBreakfast, hasSpa, hasParking)?
 * Boolean flags pollute the Reservation class and require modification for
 * every new service. With decorators, adding "Airport Transfer" service means
 * one new class — Reservation and BillingService are untouched. OCP satisfied.
 *
 * Both BaseReservationCost and all ServiceDecorators implement this interface,
 * making them transparently interchangeable from the caller's perspective.
 */
public interface ReservationCostComponent {
    Money calculateTotal();
    String getDescription();
}
