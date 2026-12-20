package ch.qos.logback.core.util;

import ch.qos.logback.core.util.TimeUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Calendar;

/**
 * Tests for {@link TimeUtil#computeStartOfNextMinute(long)}.
 */
public class TimeUtil_computeStartOfNextMinute_2_SBTest {

    @Test
    public void testComputeStartOfNextMinute() {
        // 1. Arbitrary timestamp not aligned to a minute boundary
        long now = 1_640_995_123_456L; // corresponds to some date/time with ms part != 0
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(now);
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.add(Calendar.MINUTE, 1);
        long expected = cal.getTimeInMillis();

        long actual = TimeUtil.computeStartOfNextMinute(now);
        assertEquals("The computed start of the next minute should match the Calendar based expectation",
                     expected, actual);

        // 2. Timestamp exactly on a minute boundary (e.g., xx:yy:00.000)
        cal.setTimeInMillis(0L); // epoch start (1970‑01‑01T00:00:00.000Z)
        cal.set(Calendar.MILLISECOND, 0);
        cal.set(Calendar.SECOND, 0);
        cal.add(Calendar.MINUTE, 1);
        long expectedBoundary = cal.getTimeInMillis();

        long actualBoundary = TimeUtil.computeStartOfNextMinute(0L);
        assertEquals("When the input is exactly on a minute boundary, the result should be +60 000 ms",
                     expectedBoundary, actualBoundary);
    }
}
