package ch.qos.logback.core.util;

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
        Duration dMs = new Duration(TimeUnit.MILLISECONDS.convert(5, TimeUnit.MILLISECONDS));
        assertEquals("5 milliseconds", dMs.toString());

        // seconds
        Duration dSec = new Duration(TimeUnit.MILLISECONDS.convert(2, TimeUnit.SECONDS));
        assertEquals("2 seconds", dSec.toString());

        // minutes
        Duration dMin = new Duration(TimeUnit.MILLISECONDS.convert(3, TimeUnit.MINUTES));
        assertEquals("3 minutes", dMin.toString());

        // hours
        Duration dHour = new Duration(TimeUnit.MILLISECONDS.convert(4, TimeUnit.HOURS));
        assertEquals("4 hours", dHour.toString());

        // days
        Duration dDay = new Duration(TimeUnit.MILLISECONDS.convert(5, TimeUnit.DAYS));
        assertEquals("5 days", dDay.toString());
    }
}
