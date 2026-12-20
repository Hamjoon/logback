package ch.qos.logback.core.rolling.helper;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;
import java.util.TimeZone;

public class RollingCalendar_periodBarriersCrossed_5_SBTest {

    @Test
    public void testPeriodBarriersCrossed() {
        // Prepare a RollingCalendar instance with UTC timezone and hour‑based periodicity
        RollingCalendar rc = new RollingCalendar();
        rc.setContext(new ContextAwareBase());
        rc.setTimeZone(TimeZone.getTimeZone("UTC"));
        rc.setPeriodicityType(RollingCalendar.PeriodicityType.TOP_OF_HOUR);

        // Define start = 2022‑01‑01T01:15:00.000Z
        Calendar cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        cal.set(2022, Calendar.JANUARY, 1, 1, 15, 0);
        cal.set(Calendar.MILLISECOND, 0);
        long start = cal.getTimeInMillis();

        // Define end   = 2022‑01‑01T03:45:00.000Z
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
