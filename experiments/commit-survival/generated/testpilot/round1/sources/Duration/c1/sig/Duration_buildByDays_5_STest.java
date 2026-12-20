package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class Duration_buildByDays_5_STest {

    @Test
    public void testBuildByDays() {
        // whole number of days
        Duration d1 = Duration.buildByDays(2);
        assertEquals("2 days should be 172800000 ms", 172_800_000L, d1.getMilliseconds());

        // fractional days
        Duration d2 = Duration.buildByDays(1.5);
        assertEquals("1.5 days should be 129600000 ms", 129_600_000L, d2.getMilliseconds());

        // zero days
        Duration d3 = Duration.buildByDays(0);
        assertEquals("0 days should be 0 ms", 0L, d3.getMilliseconds());

        // negative days
        Duration d4 = Duration.buildByDays(-3);
        assertEquals("-3 days should be -259200000 ms", -259_200_000L, d4.getMilliseconds());
    }
}
