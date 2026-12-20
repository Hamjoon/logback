package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractComponentTracker#getTimeout()}.
 */
public class AbstractComponentTracker_getTimeout_8_STest {

    @Test
    public void testGetTimeout() {
        // Create a real‑method mock of the abstract class so we can invoke concrete methods.
        AbstractComponentTracker tracker = Mockito.mock(AbstractComponentTracker.class, Mockito.CALLS_REAL_METHODS);

        // Capture the default timeout as initialized by the class.
        long defaultTimeout = tracker.getTimeout();

        // The default timeout should be a positive value (the rescan period).
        assertTrue("Default timeout should be positive", defaultTimeout > 0);

        // Change the timeout using the public setter and verify the getter reflects the change.
        long customTimeout = 12_345L;
        tracker.setTimeout(customTimeout);
        assertEquals("Timeout after setter should be the custom value", customTimeout, tracker.getTimeout());
    }
}
