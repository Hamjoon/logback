package ch.qos.logback.core.util;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.TimeUnit;

/**
 * Tests for {@link Duration#toString()}.
 */
public class Duration_toString_9_STest {

    @Test
    public void testToString() {
        // seconds
        Duration seconds = new Duration(5, TimeUnit.SECONDS);
        assertEquals("5 seconds", seconds.toString());

        // milliseconds (singular value but implementation uses the unit name as‑is)
        Duration millis = new Duration(1, TimeUnit.MILLISECONDS);
        assertEquals("1 milliseconds", millis.toString());

        // zero minutes
        Duration zero = new Duration(0, TimeUnit.MINUTES);
        assertEquals("0 minutes", zero.toString());
    }
}
