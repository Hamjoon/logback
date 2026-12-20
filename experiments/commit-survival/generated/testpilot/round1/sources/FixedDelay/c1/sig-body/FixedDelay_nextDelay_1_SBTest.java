package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedDelay_nextDelay_1_SBTest {

    @Test
    public void testNextDelay() {
        // Arrange: create a FixedDelay with distinct initial and subsequent delays
        long initialDelay = 123L;
        long subsequentDelay = 456L;
        FixedDelay fixedDelay = new FixedDelay(initialDelay, subsequentDelay);

        // Act & Assert: first call should return the initial delay
        long first = fixedDelay.nextDelay();
        assertEquals("First call should return the initial delay", initialDelay, first);

        // Act & Assert: second call should return the subsequent delay
        long second = fixedDelay.nextDelay();
        assertEquals("Second call should return the subsequent delay", subsequentDelay, second);

        // Act & Assert: subsequent calls should keep returning the subsequent delay
        long third = fixedDelay.nextDelay();
        assertEquals("Subsequent calls should continue to return the subsequent delay", subsequentDelay, third);
    }
}
