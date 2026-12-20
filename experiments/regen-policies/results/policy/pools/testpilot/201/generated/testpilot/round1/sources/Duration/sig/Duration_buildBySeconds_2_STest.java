package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildBySeconds_2_STest {

    @Test
    public void testBuildBySeconds() {
        // Test a typical fractional value
        Duration d = Duration.buildBySeconds(2.75);
        // 2 whole seconds
        assertEquals(2L, d.getSeconds());
        // 0.75 seconds = 750,000,000 nanoseconds
        assertEquals(750_000_000, d.getNanoseconds());
        // total milliseconds = 2 * 1000 + 750_000_000 / 1_000_000 = 2750 ms
        assertEquals(2750L, d.getMilliseconds());

        // Test zero seconds
        Duration zero = Duration.buildBySeconds(0.0);
        assertEquals(0L, zero.getSeconds());
        assertEquals(0, zero.getNanoseconds());
        assertEquals(0L, zero.getMilliseconds());

        // Test a value that is an exact integer number of seconds
        Duration whole = Duration.buildBySeconds(5.0);
        assertEquals(5L, whole.getSeconds());
        assertEquals(0, whole.getNanoseconds());
        assertEquals(5000L, whole.getMilliseconds());
    }
}
