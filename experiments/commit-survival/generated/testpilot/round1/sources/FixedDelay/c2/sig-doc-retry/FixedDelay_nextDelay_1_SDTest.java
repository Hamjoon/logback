package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class FixedDelay_nextDelay_1_SDTest {

    @Test
    public void testNextDelay() {
        // Arrange: create a FixedDelay with a known value.
        // FixedDelay's constructor expects an int, so we use an int literal.
        int fixedValue = 1234;
        FixedDelay fixedDelay = new FixedDelay(fixedValue);

        // Act & Assert: nextDelay() should always return the same fixed value.
        for (int i = 0; i < 5; i++) {
            long actual = fixedDelay.nextDelay();
            assertEquals("nextDelay() must return the configured fixed delay", (long) fixedValue, actual);
        }
    }
}
