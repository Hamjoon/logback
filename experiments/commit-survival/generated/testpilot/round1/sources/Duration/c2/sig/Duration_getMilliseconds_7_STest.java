package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_getMilliseconds_7_STest {

    @Test
    public void testGetMilliseconds() {
        // seconds
        Duration d = new Duration();
        d.setValue(1);
        d.setUnit("seconds");
        assertEquals(1000L, d.getMilliseconds());

        // minutes
        d.setValue(2);
        d.setUnit("minutes");
        assertEquals(2L * 60 * 1000, d.getMilliseconds());

        // hours
        d.setValue(3);
        d.setUnit("hours");
        assertEquals(3L * 60 * 60 * 1000, d.getMilliseconds());

        // days
        d.setValue(4);
        d.setUnit("days");
        assertEquals(4L * 24 * 60 * 60 * 1000, d.getMilliseconds());

        // milliseconds (no conversion)
        d.setValue(123);
        d.setUnit("milliseconds");
        assertEquals(123L, d.getMilliseconds());
    }
}
