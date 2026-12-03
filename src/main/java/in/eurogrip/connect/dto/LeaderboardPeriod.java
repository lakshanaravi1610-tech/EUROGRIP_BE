package in.eurogrip.connect.dto;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;

public enum LeaderboardPeriod {
    WEEK,
    MONTH;

    public LocalDate startDate(LocalDate date) {
        return this == WEEK
                ? date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
                : date.withDayOfMonth(1);
    }
}
