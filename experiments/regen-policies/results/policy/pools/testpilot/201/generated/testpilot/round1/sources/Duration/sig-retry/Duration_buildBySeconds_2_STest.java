package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildBySeconds_2_STest {

    @Test
    public void testBuildBySeconds() {
        // Test a typical fractional value
        Duration d = Duration.buildBySeconds(2.75);
        // total milliseconds = 2 * 1000 + 0.75 * 1000 = 2750 ms
        assertEquals(2750L, d.getMilliseconds());

        // Test zero seconds
        Duration zero = Duration.buildBySeconds(0.0);
        assertEquals(0L, zero.getMilliseconds());

        // Test a value that is an exact integer number of seconds
        Duration whole = Duration.buildBySeconds(5.0);
        assertEquals(5000L, whole.getMilliseconds());
    }
}
