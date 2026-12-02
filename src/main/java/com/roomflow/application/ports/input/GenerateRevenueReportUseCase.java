package com.roomflow.application.ports.input;

import com.roomflow.domain.entities.Guest;
import com.roomflow.domain.valueobjects.DateRange;
import com.roomflow.domain.valueobjects.Money;

/**
 * ISP demonstration: Revenue and Occupancy reports are separate use cases.
 * A manager requesting revenue data does not depend on occupancy methods.
 */
public interface GenerateRevenueReportUseCase {
    /** Total revenue from all CheckedOut reservations within the date range. */
    Money execute(DateRange dateRange, Guest actor);
}
