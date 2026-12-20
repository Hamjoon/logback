package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.TimeZone;

import static org.mockito.Mockito.mock;

/**
 * Tests for {@link RollingCalendar#periodBarriersCrossed(long, long)}.
 * The test covers a normal calculation (TOP_OF_HOUR) and the
 * IllegalArgumentException that must be thrown when the start time
 * is after the end time.
 */
public class RollingCalendar_periodBarriersCrossed_5_SBTest {

    @Test
    public void testPeriodBarriersCrossed() {
        // -----------------------------------------------------------------
        // 1. Normal case – TOP_OF_HOUR
        // -----------------------------------------------------------------
        RollingCalendar rc = new RollingCalendar();

        // Provide a mock Context (required by ContextAwareBase)
        Context mockContext = mock(Context.class);
        rc.setContext(mockContext);

        // Use UTC to avoid daylight‑saving surprises
        rc.setTimeZone(TimeZone.getTimeZone("UTC"));
        rc.setPeriodicityType(RollingCalendar.PeriodicityType.TOP_OF_HOUR);

        // 2023‑01‑01 10:15:30.123 UTC
        Calendar calStart = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calStart.set(2023, Calendar.JANUARY, 1, 10, 15, 30);
        calStart.set(Calendar.MILLISECOND, 123);
        long start = calStart.getTimeInMillis();

        // 2023‑01‑01 12:45:45.987 UTC
        Calendar calEnd = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        calEnd.set(2023, Calendar.JANUARY, 1, 12, 45, 45);
        calEnd.set(Calendar.MILLISECOND, 987);
        long end = calEnd.getTimeInMillis();

        // Expected: start floored to 10:00, end floored to 12:00 → 2 hour barriers crossed
        long expectedBarriers = 2L;
        long actualBarriers = rc.periodBarriersCrossed(start, end);
        assertEquals("Incorrect number of hour barriers crossed", expectedBarriers, actualBarriers);

        // -----------------------------------------------------------------
        // 2. Error case – start after end
        // -----------------------------------------------------------------
        try {
            rc.periodBarriersCrossed(end, start); // reversed order
            fail("Expected IllegalArgumentException when start > end");
        } catch (IllegalArgumentException e) {
            // expected exception – verify message contains the word "Start"
            assertTrue(e.getMessage().contains("Start"));
        }
    }
}
