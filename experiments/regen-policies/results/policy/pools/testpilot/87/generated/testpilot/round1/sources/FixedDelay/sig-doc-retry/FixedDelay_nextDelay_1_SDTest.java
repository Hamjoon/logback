package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class FixedDelay_nextDelay_1_SDTest {

    @Test
    public void testNextDelay() {
        // Arrange: create a FixedDelay with a known delay value
        int configuredDelay = 1234;               // FixedDelay expects an int, not a long
        FixedDelay fixedDelay = new FixedDelay(configuredDelay);

        // Act & Assert: nextDelay() should always return the configured value
        assertEquals("First call to nextDelay() should return the configured delay",
                configuredDelay, fixedDelay.nextDelay());

        // Subsequent calls should return the same value, proving the delay is fixed
        assertEquals("Second call to nextDelay() should still return the configured delay",
                configuredDelay, fixedDelay.nextDelay());

        assertEquals("Third call to nextDelay() should still return the configured delay",
                configuredDelay, fixedDelay.nextDelay());
    }
}
