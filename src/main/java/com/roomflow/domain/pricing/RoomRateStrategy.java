package com.roomflow.domain.pricing;

import com.roomflow.domain.entities.Room;
import com.roomflow.domain.valueobjects.DateRange;
import com.roomflow.domain.valueobjects.Money;

/**
 * Strategy Pattern — RoomRateStrategy.
 *
 * Encapsulates the algorithm for computing the base nightly rate.
 * Lives in domain/pricing because pricing rules ARE domain knowledge —
 * they are not orchestration logic (that belongs in Application Layer).
 *
 * WHY NOT switch/if in BillingService?
 * A new rate type (e.g. holiday rate) would require modifying BillingService.
 * With this interface, a new class is added and wired at the Composition Root.
 * OCP preserved.
 */
public interface RoomRateStrategy {
    /**
     * Calculates the total base cost for the entire stay.
     * @param room      the room being billed
     * @param dateRange the full stay duration
     */
    Money calculateRate(Room room, DateRange dateRange);

    String getStrategyName();
}
