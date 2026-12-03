package in.eurogrip.connect.dto;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class LeaderboardPeriodTest {

    @Test
    void weeklyPeriodStartsOnMondayAndMonthlyPeriodOnFirstDay() {
        LocalDate date = LocalDate.of(2026, 12, 3);

        assertEquals(LocalDate.of(2026, 11, 30), LeaderboardPeriod.WEEK.startDate(date));
        assertEquals(LocalDate.of(2026, 12, 1), LeaderboardPeriod.MONTH.startDate(date));
    }
}
