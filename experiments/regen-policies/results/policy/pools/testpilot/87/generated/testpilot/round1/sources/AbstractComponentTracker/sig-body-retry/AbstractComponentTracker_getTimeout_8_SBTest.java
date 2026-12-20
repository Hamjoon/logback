package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_getTimeout_8_SBTest {

    @Test
    public void testGetTimeout() {
        // Create a minimal concrete subclass of the abstract class.
        AbstractComponentTracker tracker = new AbstractComponentTracker() {
            @Override
            public void addComponent(Object component) {
                // no‑op for test
            }

            @Override
            public void removeComponent(Object component) {
                // no‑op for test
            }

            @Override
            public boolean isComponentStale(Object component) {
                // simple implementation for test purposes
                return false;
            }
        };

        // Verify that the default timeout is a positive value (the exact constant may differ
        // between Logback versions, so we only assert its sanity).
        long defaultTimeout = tracker.getTimeout();
        assertTrue("Default timeout should be a positive value", defaultTimeout > 0);

        // Change the timeout using the public setter and verify the getter reflects the change.
        long customTimeout = 12_345L;
        tracker.setTimeout(customTimeout);
        assertEquals("Timeout after setter should be the custom value",
                customTimeout,
                tracker.getTimeout());
    }
}
