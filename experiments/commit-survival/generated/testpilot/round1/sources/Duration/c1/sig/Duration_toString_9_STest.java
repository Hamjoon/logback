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
        // milliseconds
        Duration dMs = new Duration(5, TimeUnit.MILLISECONDS);
        assertEquals("5 milliseconds", dMs.toString());

        // seconds
        Duration dSec = new Duration(2, TimeUnit.SECONDS);
        assertEquals("2 seconds", dSec.toString());

        // minutes
        Duration dMin = new Duration(3, TimeUnit.MINUTES);
        assertEquals("3 minutes", dMin.toString());

        // hours
        Duration dHour = new Duration(4, TimeUnit.HOURS);
        assertEquals("4 hours", dHour.toString());

        // days
        Duration dDay = new Duration(5, TimeUnit.DAYS);
        assertEquals("5 days", dDay.toString());
    }
}
