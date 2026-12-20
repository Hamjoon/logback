package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.rolling.helper.RollingCalendar;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Calendar;

/**
 * Tests for {@link RollingCalendar#diffInMonths(long, long)}.
 */
public class RollingCalendar_diffInMonths_6_SBTest {

    /**
     * Verifies that {@code diffInMonths} correctly computes month differences
     * for various date ranges and throws an exception when the start time is
     * after the end time.
     */
    @Test
    public void testDiffInMonths() {
        // Helper to create a millisecond timestamp for a given date (UTC is not required for this test)
        java.util.function.BiFunction<Integer, Integer, Long> toMillis = (yearMonth, day) -> {
            int year = yearMonth / 100;
            int month = (yearMonth % 100) - 1; // Calendar months are 0‑based
            Calendar cal = Calendar.getInstance();
            cal.set(year, month, day, 0, 0, 0);
            cal.set(Calendar.MILLISECOND, 0);
            return cal.getTimeInMillis();
        };

        // Same month, same year → 0 months difference
        long start = toMillis.apply(202001, 15); // Jan 15, 2020
        long end   = toMillis.apply(202001, 20); // Jan 20, 2020
        assertEquals("Same month should yield 0", 0, RollingCalendar.diffInMonths(start, end));

        // Within the same year, multiple months apart → 2 months (Jan → Mar)
        start = toMillis.apply(202001, 1); // Jan 1, 2020
        end   = toMillis.apply(202003, 1); // Mar 1, 2020
        assertEquals("Jan to Mar same year should be 2 months", 2, RollingCalendar.diffInMonths(start, end));

        // Across years: Dec 2020 → Feb 2022 → 14 months
        start = toMillis.apply(202012, 31); // Dec 31, 2020
        end   = toMillis.apply(202202, 1);  // Feb 1, 2022
        assertEquals("Dec 2020 to Feb 2022 should be 14 months", 14, RollingCalendar.diffInMonths(start, end));

        // Verify that an IllegalArgumentException is thrown when start > end
        try {
            RollingCalendar.diffInMonths(end, start); // reversed order
            fail("Expected IllegalArgumentException when startTime > endTime");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("startTime cannot be larger than endTime"));
        }
    }
}
