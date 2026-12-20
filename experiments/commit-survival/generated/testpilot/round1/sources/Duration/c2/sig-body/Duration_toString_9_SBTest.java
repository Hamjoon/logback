package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_toString_9_SBTest {

    @Test
    public void testToString() {
        // milliseconds branch (less than 1000)
        Duration dMillis = new Duration(500L);
        assertEquals("500 milliseconds", dMillis.toString());

        // seconds branch (>= 1000 and < 60_000)
        Duration dSeconds = new Duration(1500L); // 1.5 seconds -> integer division yields 1
        assertEquals("1 seconds", dSeconds.toString());

        // minutes branch (>= 60_000 and < 3_600_000)
        Duration dMinutes = new Duration(120_000L); // 2 minutes
        assertEquals("2 minutes", dMinutes.toString());

        // hours branch (>= 3_600_000)
        Duration dHours = new Duration(7_200_000L); // 2 hours
        assertEquals("2 hours", dHours.toString());
    }
}
