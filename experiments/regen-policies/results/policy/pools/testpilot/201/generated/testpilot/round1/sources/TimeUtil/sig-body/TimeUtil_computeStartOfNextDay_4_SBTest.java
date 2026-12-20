package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;

/**
 * Test class for {@link TimeUtil#computeStartOfNextDay(long)}.
 * Contains a single test that verifies the method returns the exact
 * start of the next day (midnight) for a given timestamp.
 */
public class TimeUtil_computeStartOfNextDay_4_SBTest {

    @Test
    public void testComputeStartOfNextDay() {
        // Arrange: a known point in time (2023‑03‑15 13:45:30.123) in the default time‑zone.
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.YEAR, 2023);
        cal.set(Calendar.MONTH, Calendar.MARCH); // months are zero‑based
        cal.set(Calendar.DAY_OF_MONTH, 15);
        cal.set(Calendar.HOUR_OF_DAY, 13);
        cal.set(Calendar.MINUTE, 45);
        cal.set(Calendar.SECOND, 30);
        cal.set(Calendar.MILLISECOND, 123);
        long now = cal.getTimeInMillis();

        // Expected: start of the next day (2023‑03‑16 00:00:00.000).
        Calendar expectedCal = (Calendar) cal.clone();
        expectedCal.add(Calendar.DAY_OF_MONTH, 1);
        expectedCal.set(Calendar.HOUR_OF_DAY, 0);
        expectedCal.set(Calendar.MINUTE, 0);
        expectedCal.set(Calendar.SECOND, 0);
        expectedCal.set(Calendar.MILLISECOND, 0);
        long expected = expectedCal.getTimeInMillis();

        // Act: invoke the method under test.
        long actual = TimeUtil.computeStartOfNextDay(now);

        // Assert: the computed value matches the expected midnight of the next day.
        assertEquals("The start of the next day should be midnight of the following calendar day",
                     expected, actual);
    }
}
