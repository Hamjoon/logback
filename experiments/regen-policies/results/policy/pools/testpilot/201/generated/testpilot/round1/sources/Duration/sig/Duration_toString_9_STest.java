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
        // Default state: duration = 0, unit = MILLISECONDS
        Duration d = new Duration();
        assertEquals("0 milliseconds", d.toString());

        // Set a non‑default unit and value
        d.setDuration(5);
        d.setUnit(TimeUnit.SECONDS);
        assertEquals("5 seconds", d.toString());

        // Another unit/value combination
        d.setDuration(123);
        d.setUnit(TimeUnit.MINUTES);
        assertEquals("123 minutes", d.toString());
    }
}
