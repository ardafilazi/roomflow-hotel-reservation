package com.roomflow.domain.entities;

import com.roomflow.domain.states.room.RoomState;
import com.roomflow.domain.states.room.RoomStateContext;
import com.roomflow.domain.states.room.RoomStateFactory;
import com.roomflow.domain.valueobjects.Money;
import com.roomflow.domain.valueobjects.RoomType;

/**
 * Domain entity representing a hotel room.
 *
 * STATE PATTERN context object: Room holds a reference to its current RoomState
 * and delegates all lifecycle transitions to it. The room itself has no
 * conditional logic — each state object encapsulates what is valid from that state.
 *
 * Clean Architecture compliance: Room knows nothing about repositories,
 * services, or the presentation layer.
 */
public class Room implements RoomStateContext {

    private final String roomNumber;
    private final RoomType roomType;
    private final int capacity;
    private final Money dailyRate;
    private RoomState currentState;

    public Room(String roomNumber, RoomType roomType, int capacity, Money dailyRate) {
        this.roomNumber   = roomNumber;
        this.roomType     = roomType;
        this.capacity     = capacity;
        this.dailyRate    = dailyRate;
        this.currentState = RoomStateFactory.available(); // every room starts Available
    }

    // ── State Pattern delegation ──────────────────────────────────────────────

    public void reserve()            { currentState.onReserve(this);            }
    public void checkIn()            { currentState.onCheckIn(this);            }
    public void checkOut()           { currentState.onCheckOut(this);           }
    public void cleaningComplete()   { currentState.onCleaningComplete(this);   }
    public void startMaintenance()   { currentState.onMaintenance(this);        }
    public void maintenanceComplete(){ currentState.onMaintenanceComplete(this); }
    public void cancelReservation()  { currentState.onCancel(this);             }

    /** Called exclusively by concrete RoomState implementations. */
    @Override
    public void setState(RoomState newState) {
        this.currentState = newState;
    }

    public boolean isAvailable() {
        return "Available".equals(currentState.getStateName());
    }

    /** Delegates to state — true means Cleaning or Maintenance: skip in availability search. */
    public boolean blocksReservationSearch() {
        return currentState.blocksReservationSearch();
    }

    // ── Getters ──────────────────────────────────────────────────────────────

    public String   getRoomNumber()  { return roomNumber;  }
    public RoomType getRoomType()    { return roomType;    }
    public int      getCapacity()    { return capacity;    }
    public Money    getDailyRate()   { return dailyRate;   }
    public String   getStateName()   { return currentState.getStateName(); }
    public RoomState getCurrentState() { return currentState; }

    @Override
    public String toString() {
        return String.format("Room %s [%s] Cap:%d Rate:%s State:%s",
            roomNumber, roomType.getDisplayName(), capacity, dailyRate, currentState.getStateName());
    }
}
