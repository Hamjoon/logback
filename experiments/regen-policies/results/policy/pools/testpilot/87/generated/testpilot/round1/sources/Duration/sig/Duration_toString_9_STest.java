package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.TimeUnit;

/**
 * Tests for {@link Duration#toString()}.
 */
public class Duration_toString_9_STest {

    @Test
    public void testToString() {
        // seconds
        Duration dSec = new Duration(5, TimeUnit.SECONDS);
        assertEquals("5 seconds", dSec.toString());

        // milliseconds
        Duration dMs = new Duration(123, TimeUnit.MILLISECONDS);
        assertEquals("123 milliseconds", dMs.toString());

        // minutes
        Duration dMin = new Duration(2, TimeUnit.MINUTES);
        assertEquals("2 minutes", dMin.toString());

        // hours
        Duration dHour = new Duration(1, TimeUnit.HOURS);
        assertEquals("1 hours", dHour.toString());

        // days
        Duration dDay = new Duration(7, TimeUnit.DAYS);
        assertEquals("7 days", dDay.toString());

        // nanoseconds (edge case)
        Duration dNano = new Duration(0, TimeUnit.NANOSECONDS);
        assertEquals("0 nanoseconds", dNano.toString());
    }
}
