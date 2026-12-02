package com.roomflow.domain.pricing;

import com.roomflow.domain.entities.Room;
import com.roomflow.domain.valueobjects.DateRange;
import com.roomflow.domain.valueobjects.Money;

import java.time.DayOfWeek;
import java.time.LocalDate;

/**
 * Applies a 20% surcharge on Friday and Saturday nights.
 * All other nights are billed at the standard daily rate.
 *
 * WHY separate class instead of a boolean flag in WeekdayRateStrategy?
 * Each strategy is independently testable and replaceable.
 * The rate calculation algorithm is entirely self-contained here.
 */
public class WeekendRateStrategy implements RoomRateStrategy {

    private static final double WEEKEND_SURCHARGE = 1.20;

    @Override
    public Money calculateRate(Room room, DateRange dateRange) {
        Money total = Money.ZERO;
        LocalDate cursor = dateRange.getCheckIn();
        while (cursor.isBefore(dateRange.getCheckOut())) {
            DayOfWeek day = cursor.getDayOfWeek();
            boolean isWeekend = (day == DayOfWeek.FRIDAY || day == DayOfWeek.SATURDAY);
            Money nightRate = isWeekend
                ? room.getDailyRate().multiply(WEEKEND_SURCHARGE)
                : room.getDailyRate();
            total = total.add(nightRate);
            cursor = cursor.plusDays(1);
        }
        return total;
    }

    @Override
    public String getStrategyName() { return "Weekend Rate (20% surcharge on Fri/Sat)"; }
}
