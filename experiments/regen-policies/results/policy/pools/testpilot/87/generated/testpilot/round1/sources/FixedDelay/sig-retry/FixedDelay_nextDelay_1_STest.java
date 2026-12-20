package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedDelay_nextDelay_1_STest {

    @Test
    public void testNextDelay() {
        // Arrange: create a FixedDelay with a known constant value
        long expectedDelay = 5_000L; // 5 seconds in milliseconds
        FixedDelay fixedDelay = new FixedDelay((int) expectedDelay); // FixedDelay expects an int

        // Act & Assert: nextDelay() should always return the same constant value
        for (int i = 0; i < 3; i++) {
            long actual = fixedDelay.nextDelay();
            assertEquals(
                "nextDelay() must return the configured fixed delay on every call",
                expectedDelay,
                actual
            );
        }
    }
}
