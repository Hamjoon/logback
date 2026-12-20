package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedDelay_nextDelay_1_STest {

    @Test
    public void testNextDelay() {
        // Arrange: create a FixedDelay with a known delay value
        int expectedDelay = 2500;               // FixedDelay expects an int, not a long
        FixedDelay fixedDelay = new FixedDelay(expectedDelay);

        // Act & Assert: nextDelay() should always return the same value
        assertEquals("First call to nextDelay() should return the configured delay",
                expectedDelay, fixedDelay.nextDelay());

        // Subsequent calls should return the same value as well
        assertEquals("Second call to nextDelay() should return the same configured delay",
                expectedDelay, fixedDelay.nextDelay());

        assertEquals("Third call to nextDelay() should still return the same configured delay",
                expectedDelay, fixedDelay.nextDelay());
    }
}
