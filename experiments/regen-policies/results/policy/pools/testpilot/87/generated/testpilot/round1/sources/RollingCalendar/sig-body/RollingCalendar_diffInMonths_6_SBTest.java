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
import java.util.TimeZone;

/**
 * Tests for {@link RollingCalendar#diffInMonths(long, long)}.
 */
public class RollingCalendar_diffInMonths_6_SBTest {

    @Test
    public void testDiffInMonths() {
        // Use a fixed time zone to avoid DST / locale issues
        TimeZone utc = TimeZone.getTimeZone("UTC");

        // ---- same month, same year ----
        Calendar start = Calendar.getInstance(utc);
        start.set(2023, Calendar.JANUARY, 15, 0, 0, 0);
        start.set(Calendar.MILLISECOND, 0);

        Calendar endSameMonth = Calendar.getInstance(utc);
        endSameMonth.set(2023, Calendar.JANUARY, 20, 0, 0, 0);
        endSameMonth.set(Calendar.MILLISECOND, 0);

        assertEquals("Diff within the same month should be 0",
                0,
                RollingCalendar.diffInMonths(start.getTimeInMillis(), endSameMonth.getTimeInMillis()));

        // ---- different months, same year ----
        Calendar endDifferentMonth = Calendar.getInstance(utc);
        endDifferentMonth.set(2023, Calendar.MARCH, 5, 0, 0, 0);
        endDifferentMonth.set(Calendar.MILLISECOND, 0);

        assertEquals("Diff from Jan to Mar in same year should be 2 months",
                2,
                RollingCalendar.diffInMonths(start.getTimeInMillis(), endDifferentMonth.getTimeInMillis()));

        // ---- across years ----
        Calendar endAcrossYears = Calendar.getInstance(utc);
        endAcrossYears.set(2025, Calendar.FEBRUARY, 1, 0, 0, 0);
        endAcrossYears.set(Calendar.MILLISECOND, 0);

        int expectedAcrossYears = (2025 - 2023) * 12 + (Calendar.FEBRUARY - Calendar.JANUARY);
        assertEquals("Diff across years should be calculated correctly",
                expectedAcrossYears,
                RollingCalendar.diffInMonths(start.getTimeInMillis(), endAcrossYears.getTimeInMillis()));

        // ---- startTime > endTime should throw IllegalArgumentException ----
        try {
            RollingCalendar.diffInMonths(endAcrossYears.getTimeInMillis(), start.getTimeInMillis());
            fail("Expected IllegalArgumentException when startTime > endTime");
        } catch (IllegalArgumentException e) {
            // expected exception
            assertThat(e.getMessage(), Matchers.containsString("startTime cannot be larger than endTime"));
        }
    }
}
