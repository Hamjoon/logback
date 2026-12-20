package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class FixedDelay_nextDelay_1_SDTest {

    @Test
    public void testNextDelay() {
        // Arrange: create a FixedDelay with a known delay value.
        // The constructor FixedDelay(long, long) expects the delay and a (unused) maxDelay.
        long expectedDelay = 5_000L; // 5 seconds in milliseconds
        FixedDelay fixedDelay = new FixedDelay(expectedDelay, expectedDelay);

        // Act & Assert: nextDelay should always return the configured value.
        long firstCall = fixedDelay.nextDelay();
        assertEquals(
                "First call to nextDelay() should return the configured delay",
                expectedDelay, firstCall);

        long secondCall = fixedDelay.nextDelay();
        assertEquals(
                "Subsequent calls to nextDelay() should return the same configured delay",
                expectedDelay, secondCall);

        // Additional sanity check: the delay must be non‑negative.
        assertTrue("Delay should never be negative", firstCall >= 0);
    }
}
