// Use this package and copy the imports your test needs.
package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.concurrent.TimeUnit;

// ch.qos.logback.core.util.Duration
// public long getMilliseconds()
public class Duration_getMilliseconds_7_STest {

    @Test
    public void testGetMilliseconds() {
        // milliseconds – identity conversion
        Duration dMillis = new Duration(123, TimeUnit.MILLISECONDS);
        assertEquals(123L, dMillis.getMilliseconds());

        // seconds – 1 s = 1 000 ms
        Duration dSeconds = new Duration(2, TimeUnit.SECONDS);
        assertEquals(2_000L, dSeconds.getMilliseconds());

        // minutes – 1 min = 60 000 ms
        Duration dMinutes = new Duration(1, TimeUnit.MINUTES);
        assertEquals(60_000L, dMinutes.getMilliseconds());

        // hours – 1 h = 3 600 000 ms
        Duration dHours = new Duration(1, TimeUnit.HOURS);
        assertEquals(3_600_000L, dHours.getMilliseconds());

        // days – 1 d = 86 400 000 ms
        Duration dDays = new Duration(1, TimeUnit.DAYS);
        assertEquals(86_400_000L, dDays.getMilliseconds());

        // negative value – ensure sign is preserved
        Duration dNegative = new Duration(-5, TimeUnit.SECONDS);
        assertEquals(-5_000L, dNegative.getMilliseconds());
    }
}
