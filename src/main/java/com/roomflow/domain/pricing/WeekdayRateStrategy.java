package com.roomflow.domain.pricing;

import com.roomflow.domain.entities.Room;
import com.roomflow.domain.valueobjects.DateRange;
import com.roomflow.domain.valueobjects.Money;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Applies the room's base daily rate for each night.
 * Weekday nights (Mon–Thu) use the standard rate.
 * This is the default strategy for most reservations.
 */
public class WeekdayRateStrategy implements RoomRateStrategy {

    @Override
    public Money calculateRate(Room room, DateRange dateRange) {
        Money total = Money.ZERO;
        LocalDate cursor = dateRange.getCheckIn();
        while (cursor.isBefore(dateRange.getCheckOut())) {
            total = total.add(room.getDailyRate());
            cursor = cursor.plusDays(1);
        }
        return total;
    }

    @Override
    public String getStrategyName() { return "Weekday Rate"; }
}
