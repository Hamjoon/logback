package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedDelay_nextDelay_1_SBTest {

    @Test
    public void testNextDelay() {
        // Arrange: create a FixedDelay with distinct initial and subsequent delays
        long initialDelay = 100L;
        long subsequentDelay = 200L;
        FixedDelay fixedDelay = new FixedDelay(initialDelay, subsequentDelay);

        // Act & Assert: first call should return the initial delay
        assertEquals("First call should return the initial delay", initialDelay, fixedDelay.nextDelay());

        // Act & Assert: second call should return the subsequent delay
        assertEquals("Second call should return the subsequent delay", subsequentDelay, fixedDelay.nextDelay());

        // Act & Assert: subsequent calls should keep returning the subsequent delay
        assertEquals("Third call should continue returning the subsequent delay", subsequentDelay, fixedDelay.nextDelay());
        assertEquals("Fourth call should continue returning the subsequent delay", subsequentDelay, fixedDelay.nextDelay());
    }
}
