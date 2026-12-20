package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByDays_5_SBTest {

    @Test
    public void testBuildByDays() {
        // whole number of days
        Duration wholeDays = Duration.buildByDays(2.0);
        long expectedWhole = 2L * 24 * 60 * 60 * 1000; // 2 days in milliseconds
        assertEquals("Milliseconds for 2 whole days", expectedWhole, wholeDays.getMilliseconds());

        // fractional days (should be truncated after conversion to long)
        double fractional = 0.75; // three quarters of a day
        Duration fractionalDays = Duration.buildByDays(fractional);
        long expectedFractional = (long) (fractional * 24 * 60 * 60 * 1000);
        assertEquals("Milliseconds for 0.75 days", expectedFractional, fractionalDays.getMilliseconds());

        // negative days – use rounding to match Duration's implementation
        Duration negativeDays = Duration.buildByDays(-1.2);
        long expectedNegative = Math.round(-1.2 * 24 * 60 * 60 * 1000);
        assertEquals("Milliseconds for -1.2 days", expectedNegative, negativeDays.getMilliseconds());
    }
}
