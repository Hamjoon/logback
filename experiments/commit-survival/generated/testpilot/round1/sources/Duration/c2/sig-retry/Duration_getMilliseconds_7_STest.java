package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_getMilliseconds_7_STest {

    @Test
    public void testGetMilliseconds() {
        // seconds
        Duration d = new Duration(1L, "seconds");
        assertEquals(1000L, d.getMilliseconds());

        // minutes
        d = new Duration(2L, "minutes");
        assertEquals(2L * 60 * 1000, d.getMilliseconds());

        // hours
        d = new Duration(3L, "hours");
        assertEquals(3L * 60 * 60 * 1000, d.getMilliseconds());

        // days
        d = new Duration(4L, "days");
        assertEquals(4L * 24 * 60 * 60 * 1000, d.getMilliseconds());

        // milliseconds (no conversion)
        d = new Duration(123L, "milliseconds");
        assertEquals(123L, d.getMilliseconds());
    }
}
