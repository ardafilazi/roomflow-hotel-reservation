package com.roomflow.domain.valueobjects;

/**
 * Optional add-on services a Guest may attach to a Reservation.
 * Prices are domain constants — defined here so the Decorator chain
 * can read them without depending on external configuration.
 */
public enum ServiceType {
    BREAKFAST("Breakfast", 250.00),
    SPA      ("Spa Access", 500.00),
    PARKING  ("Parking",    150.00);

    private final String displayName;
    private final double dailyPrice;

    ServiceType(String displayName, double dailyPrice) {
        this.displayName = displayName;
        this.dailyPrice  = dailyPrice;
    }

    public String getDisplayName() { return displayName; }
    public double getDailyPrice()  { return dailyPrice;  }
}
