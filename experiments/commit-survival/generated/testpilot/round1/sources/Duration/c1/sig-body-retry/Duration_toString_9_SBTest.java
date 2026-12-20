package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_toString_9_SBTest {

    @Test
    public void testToString() {
        // milliseconds branch (value less than 1 second)
        Duration millis = new Duration(500L);
        millis.setUnit("milliseconds");
        assertEquals("500 milliseconds", millis.toString());

        // exactly at the second boundary – should be expressed in seconds
        Duration oneSecond = new Duration(1000L);
        oneSecond.setUnit("milliseconds");
        assertEquals("1 seconds", oneSecond.toString());

        // seconds branch (value less than 1 minute)
        Duration seconds = new Duration(2L);
        seconds.setUnit("seconds");               // 2 000 ms
        assertEquals("2 seconds", seconds.toString());

        // minutes branch (value less than 1 hour)
        Duration minutes = new Duration(3L);
        minutes.setUnit("minutes");               // 180 000 ms
        assertEquals("3 minutes", minutes.toString());

        // hours branch (value equal to or greater than 1 hour)
        Duration hours = new Duration(4L);
        hours.setUnit("hours");                   // 14 400 000 ms
        assertEquals("4 hours", hours.toString());
    }
}
