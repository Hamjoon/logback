package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_getTimeout_8_SBTest {

    @Test
    public void testGetTimeout() {
        // Create a minimal concrete implementation of the abstract class
        AbstractComponentTracker tracker = new AbstractComponentTracker() {
            @Override
            public void start() {
                // no‑op
            }

            @Override
            public void stop() {
                // no‑op
            }

            @Override
            public boolean isStarted() {
                return false;
            }

            @Override
            public boolean isComponentStale(Object component) {
                // For the purpose of this test we can simply say components are never stale
                return false;
            }
        };

        // Verify the default timeout matches the constant defined by AbstractComponentTracker
        long defaultTimeout = tracker.getTimeout();
        assertEquals("Default timeout should be AbstractComponentTracker.DEFAULT_TIMEOUT_MILLIS",
                AbstractComponentTracker.DEFAULT_TIMEOUT_MILLIS, defaultTimeout);

        // Change the timeout and verify the getter reflects the new value
        long newTimeout = 12_345L;
        tracker.setTimeout(newTimeout);
        assertEquals("Timeout after setting should be the new value", newTimeout, tracker.getTimeout());
    }
}
