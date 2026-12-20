package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.TimeZone;

/**
 * Fixed test for {@link RollingCalendar#periodBarriersCrossed(long, long)}.
 *
 * The original test used a non‑existent no‑arg constructor and tried to call
 * methods that are not part of the public API of {@code RollingCalendar}.
 * This version creates the calendar with a date pattern that forces hour‑based
 * periodicity, sets the desired time‑zone and then verifies the number of
 * period barriers crossed as well as the expected {@code IllegalArgumentException}
 * when the start instant is after the end instant.
 */
public class RollingCalendar_periodBarriersCrossed_5_SBTest {

    @Test
    public void testPeriodBarriersCrossed() {
        // Create a RollingCalendar that rolls on an hourly basis.
        // The pattern "yyyy-MM-dd-HH" forces TOP_OF_HOUR periodicity.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd-HH");
        rc.setTimeZone(TimeZone.getTimeZone("UTC"));

        // start = 2022‑01‑01T01:15:00.000Z
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2022, Calendar.JANUARY, 1, 1, 15, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long start = cal.getTimeInMillis();

        // end   = 2022‑01‑01T03:45:00.000Z
        cal.set(2022, Calendar.JANUARY, 1, 3, 45, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long end = cal.getTimeInMillis();

        // The start of the hour for start is 01:00, for end is 03:00.
        // Hence two hour‑boundaries are crossed (01→02, 02→03).
        long crossed = rc.periodBarriersCrossed(start, end);
        assertEquals("Expected two hour barriers to be crossed", 2L, crossed);

        // Verify that a start time after the end time throws IllegalArgumentException
        try {
            rc.periodBarriersCrossed(end, start);
            fail("Expected IllegalArgumentException when start > end");
        } catch (IllegalArgumentException e) {
            // expected exception
        }
    }
}
