// Use this package and copy the imports your test needs.
package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.TimeUnit;

/**
 * Tests for {@link Duration#getMilliseconds()}.
 *
 * The {@link Duration} class in the version used by the kata only provides a
 * constructor that accepts a single {@code long} argument representing a
 * duration in **milliseconds**.  Therefore the test creates the {@code Duration}
 * instances by converting the desired amount of time to milliseconds before
 * passing the value to the constructor.
 */
public class Duration_getMilliseconds_7_STest {

    @Test
    public void testGetMilliseconds() {
        // milliseconds – identity conversion
        Duration dMillis = new Duration(123L);
        assertEquals(123L, dMillis.getMilliseconds());

        // seconds – 1 s = 1 000 ms
        Duration dSeconds = new Duration(TimeUnit.SECONDS.toMillis(2L));
        assertEquals(2_000L, dSeconds.getMilliseconds());

        // minutes – 1 min = 60 000 ms
        Duration dMinutes = new Duration(TimeUnit.MINUTES.toMillis(1L));
        assertEquals(60_000L, dMinutes.getMilliseconds());

        // hours – 1 h = 3 600 000 ms
        Duration dHours = new Duration(TimeUnit.HOURS.toMillis(1L));
        assertEquals(3_600_000L, dHours.getMilliseconds());

        // days – 1 d = 86 400 000 ms
        Duration dDays = new Duration(TimeUnit.DAYS.toMillis(1L));
        assertEquals(86_400_000L, dDays.getMilliseconds());

        // negative value – ensure sign is preserved
        Duration dNegative = new Duration(TimeUnit.SECONDS.toMillis(-5L));
        assertEquals(-5_000L, dNegative.getMilliseconds());
    }
}
