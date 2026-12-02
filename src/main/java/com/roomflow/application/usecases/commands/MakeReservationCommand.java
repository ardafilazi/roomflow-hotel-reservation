package com.roomflow.application.usecases.commands;

import com.roomflow.domain.policies.CancellationPolicy;
import com.roomflow.domain.valueobjects.DateRange;
import com.roomflow.domain.valueobjects.ServiceType;

import java.util.ArrayList;
import java.util.List;

/**
 * Command object for the MakeReservationUseCase.
 *
 * WHY COMMAND OBJECT instead of 6+ parameters?
 * - Parameter lists are fragile (wrong order = silent bugs)
 * - Command is self-documenting and extensible without changing the interface
 * - Presentation layer constructs the command; use case consumes it
 *
 * Only used here because MakeReservation is genuinely complex (6+ fields).
 * Simpler use cases (CheckIn, CheckOut) use plain parameters.
 */
public class MakeReservationCommand {

    private final String             guestId;
    private final String             roomNumber;
    private final DateRange          dateRange;
    private final int                guestCount;
    private final CancellationPolicy cancellationPolicy;
    private final List<ServiceType>  services;

    public MakeReservationCommand(String guestId, String roomNumber,
                                  DateRange dateRange, int guestCount,
                                  CancellationPolicy cancellationPolicy,
                                  List<ServiceType> services) {
        this.guestId            = guestId;
        this.roomNumber         = roomNumber;
        this.dateRange          = dateRange;
        this.guestCount         = guestCount;
        this.cancellationPolicy = cancellationPolicy;
        this.services           = services != null ? new ArrayList<>(services) : new ArrayList<>();
    }

    public String             getGuestId()            { return guestId;            }
    public String             getRoomNumber()          { return roomNumber;          }
    public DateRange          getDateRange()           { return dateRange;           }
    public int                getGuestCount()          { return guestCount;          }
    public CancellationPolicy getCancellationPolicy()  { return cancellationPolicy;  }
    public List<ServiceType>  getServices()            { return services;            }
}
