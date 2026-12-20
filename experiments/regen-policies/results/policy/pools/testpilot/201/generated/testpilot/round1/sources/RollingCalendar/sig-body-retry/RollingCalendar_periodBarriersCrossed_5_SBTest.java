package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests for {@link RollingCalendar#periodBarriersCrossed(long, long)}.
 * The test covers a normal calculation (daily periodicity) and the
 * {@link IllegalArgumentException} that must be thrown when the start time is
 * after the end time.
 */
public class RollingCalendar_periodBarriersCrossed_5_SBTest {

    @Test
    public void testPeriodBarriersCrossed() {
        // Create a RollingCalendar that rolls over daily.
        // The constructor that exists takes only the date pattern.
        RollingCalendar rc = new RollingCalendar("'.'yyyy-MM-dd");
        rc.setTimeZone(TimeZone.getTimeZone("UTC")); // use a fixed zone to avoid DST issues

        // Build start = 2023‑01‑01 00:00:00.000 UTC
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2023, Calendar.JANUARY, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long start = cal.getTimeInMillis();

        // Build end = 2023‑01‑04 12:34:56.789 UTC
        cal.set(2023, Calendar.JANUARY, 4, 12, 34, 56);
        cal.set(Calendar.MILLISECOND, 789);
        long end = cal.getTimeInMillis();

        // Expected: three day‑boundaries (01→02, 02→03, 03→04)
        long expectedBarriers = 3L;
        long actualBarriers = rc.periodBarriersCrossed(start, end);
        assertEquals("Number of day barriers crossed is incorrect", expectedBarriers, actualBarriers);

        // Verify that an IllegalArgumentException is thrown when start > end
        try {
            rc.periodBarriersCrossed(end, start);
            fail("Expected IllegalArgumentException when start > end");
        } catch (IllegalArgumentException e) {
            assertEquals("Start cannot come before end", e.getMessage());
        }
    }
}
