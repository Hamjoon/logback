package ch.qos.logback.core.hook;

import ch.qos.logback.core.hook.DefaultShutdownHook;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefaultShutdownHook_getDelay_1_STest {

    @Test
    public void testGetDelay() {
        // Create the hook using its default constructor
        DefaultShutdownHook hook = new DefaultShutdownHook();

        // Retrieve the delay
        Duration delay = hook.getDelay();

        // The delay must never be null
        assertNotNull("Delay should not be null", delay);

        // The delay must be non‑negative
        assertTrue("Delay should be non‑negative", delay.getMilliseconds() >= 0L);

        // By default Logback defines the shutdown hook delay as zero milliseconds
        assertEquals("Default delay should be zero milliseconds", 0L, delay.getMilliseconds());
    }
}
