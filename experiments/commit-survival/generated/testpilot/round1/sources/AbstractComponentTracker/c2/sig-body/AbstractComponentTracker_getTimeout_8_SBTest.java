package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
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
        };

        // Verify the default timeout matches the constant defined by Logback
        long defaultTimeout = tracker.getTimeout();
        assertEquals("Default timeout should be CoreConstants.DEFAULT_TIMEOUT_MILLIS",
                CoreConstants.DEFAULT_TIMEOUT_MILLIS, defaultTimeout);

        // Change the timeout and verify the getter reflects the new value
        long newTimeout = 12_345L;
        tracker.setTimeout(newTimeout);
        assertEquals("Timeout after setting should be the new value", newTimeout, tracker.getTimeout());
    }
}
