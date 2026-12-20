package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_toString_9_SBTest {

    @Test
    public void testToString() {
        // milliseconds (less than 1 second)
        Duration dMs = Duration.valueOf("999 milliseconds");
        assertEquals("999 milliseconds", dMs.toString());

        // seconds (exactly 1 second and a typical seconds value)
        Duration dSecExact = Duration.valueOf("1000 milliseconds"); // 1 second
        assertEquals("1 seconds", dSecExact.toString());

        Duration dSecTypical = Duration.valueOf("45 seconds");
        assertEquals("45 seconds", dSecTypical.toString());

        // minutes (exactly 1 minute and a typical minutes value)
        Duration dMinExact = Duration.valueOf("60000 milliseconds"); // 1 minute
        assertEquals("1 minutes", dMinExact.toString());

        Duration dMinTypical = Duration.valueOf("5 minutes");
        assertEquals("5 minutes", dMinTypical.toString());

        // hours (exactly 1 hour and a typical hours value)
        Duration dHourExact = Duration.valueOf("3600000 milliseconds"); // 1 hour
        assertEquals("1 hours", dHourExact.toString());

        Duration dHourTypical = Duration.valueOf("2 hours");
        assertEquals("2 hours", dHourTypical.toString());
    }
}
