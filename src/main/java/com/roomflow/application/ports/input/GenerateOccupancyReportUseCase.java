package com.roomflow.application.ports.input;

import com.roomflow.domain.entities.Guest;
import com.roomflow.domain.valueobjects.DateRange;

public interface GenerateOccupancyReportUseCase {
    /**
     * Returns occupancy rate as a percentage (0.0 – 100.0).
     * Calculated as: (total occupied room-nights / total available room-nights) * 100
     */
    double execute(DateRange dateRange, Guest actor);
}
