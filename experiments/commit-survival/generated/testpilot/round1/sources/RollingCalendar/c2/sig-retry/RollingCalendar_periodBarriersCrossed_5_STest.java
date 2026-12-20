package ch.qos.logback.core.rolling.helper;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Calendar;
import java.util.TimeZone;

/**
 * Tests for {@link RollingCalendar#periodBarriersCrossed(long, long)}.
 */
public class RollingCalendar_periodBarriersCrossed_5_STest {

    @Test
    public void testPeriodBarriersCrossed() {
        // Use a UTC calendar to avoid timezone‑related flakiness.
        Calendar utc = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        utc.setLenient(false);

        // Create a RollingCalendar with a daily period (date pattern without time component).
        // The constructor that accepts only the pattern is sufficient for this test.
        RollingCalendar rc = new RollingCalendar("yyyy-MM-dd");

        // ---------- Scenario 1: crossing two daily barriers ----------
        // start: 2021‑01‑01 10:00:00 UTC
        utc.set(2021, Calendar.JANUARY, 1, 10, 0, 0);
        utc.set(Calendar.MILLISECOND, 0);
        long start = utc.getTimeInMillis();

        // end:   2021‑01‑03 09:00:00 UTC (two midnights have passed: 2021‑01‑02 00:00 and 2021‑01‑03 00:00)
        utc.set(2021, Calendar.JANUARY, 3, 9, 0, 0);
        utc.set(Calendar.MILLISECOND, 0);
        long end = utc.getTimeInMillis();

        long crossed = rc.periodBarriersCrossed(start, end);
        assertEquals("Two daily period barriers should be crossed", 2L, crossed);

        // ---------- Scenario 2: no barrier crossed within the same day ----------
        // start: 2021‑01‑04 01:00:00 UTC
        utc.set(2021, Calendar.JANUARY, 4, 1, 0, 0);
        utc.set(Calendar.MILLISECOND, 0);
        start = utc.getTimeInMillis();

        // end:   2021‑01‑04 23:00:00 UTC (still the same day)
        utc.set(2021, Calendar.JANUARY, 4, 23, 0, 0);
        utc.set(Calendar.MILLISECOND, 0);
        end = utc.getTimeInMillis();

        crossed = rc.periodBarriersCrossed(start, end);
        assertEquals("No daily period barrier should be crossed when start and end are within the same day", 0L, crossed);
    }
}
