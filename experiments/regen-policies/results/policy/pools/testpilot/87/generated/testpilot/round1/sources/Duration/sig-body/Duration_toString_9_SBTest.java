package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_toString_9_SBTest {

    @Test
    public void testToString() {
        // milliseconds branch (less than 1 second)
        Duration dMillis = new Duration(999);
        assertEquals("999 milliseconds", dMillis.toString());

        // seconds branch (>= 1 second and < 1 minute)
        Duration dSecondExact = new Duration(1000);
        assertEquals("1 seconds", dSecondExact.toString());

        Duration dSecondRounded = new Duration(1500); // integer division truncates
        assertEquals("1 seconds", dSecondRounded.toString());

        Duration dSecondsMax = new Duration(59_999);
        assertEquals("59 seconds", dSecondsMax.toString());

        // minutes branch (>= 1 minute and < 1 hour)
        Duration dMinuteExact = new Duration(60_000);
        assertEquals("1 minutes", dMinuteExact.toString());

        Duration dMinutesMax = new Duration(3_599_999);
        assertEquals("59 minutes", dMinutesMax.toString());

        // hours branch (>= 1 hour)
        Duration dHourExact = new Duration(3_600_000);
        assertEquals("1 hours", dHourExact.toString());

        Duration dHoursMultiple = new Duration(7_200_000); // 2 hours
        assertEquals("2 hours", dHoursMultiple.toString());
    }
}
