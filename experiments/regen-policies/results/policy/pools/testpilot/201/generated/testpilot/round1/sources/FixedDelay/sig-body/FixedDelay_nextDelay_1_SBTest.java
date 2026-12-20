package ch.qos.logback.core.util;

import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;

public class FixedDelay_nextDelay_1_SBTest {

    @Test
    public void testNextDelay() {
        // Create a FixedDelay with an initial delay of 100 and a subsequent delay of 200
        FixedDelay fd = new FixedDelay(100L, 200L);

        // First call should return the initial delay
        long first = fd.nextDelay();
        assertEquals("First call should return the initial delay", 100L, first);

        // Second call should return the subsequent delay
        long second = fd.nextDelay();
        assertEquals("Second call should return the subsequent delay", 200L, second);

        // Further calls should keep returning the subsequent delay
        long third = fd.nextDelay();
        assertEquals("Subsequent calls should continue returning the subsequent delay", 200L, third);
    }
}
