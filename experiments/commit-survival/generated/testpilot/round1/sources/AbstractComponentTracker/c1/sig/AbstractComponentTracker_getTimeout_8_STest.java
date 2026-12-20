package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_getTimeout_8_STest {

    // Minimal concrete implementation of the abstract class
    private static class TestTracker extends AbstractComponentTracker {
        @Override
        public void add(Object component) {
            // no‑op for testing
        }

        @Override
        public void remove(Object component) {
            // no‑op for testing
        }

        @Override
        public void clear() {
            // no‑op for testing
        }
    }

    @Test
    public void testGetTimeout() {
        TestTracker tracker = new TestTracker();

        // Verify the default timeout supplied by CoreConstants
        assertEquals(CoreConstants.DEFAULT_COMPONENT_TRACKER_TIMEOUT, tracker.getTimeout());

        // Change the timeout and verify the getter reflects the new value
        long newTimeout = 12345L;
        tracker.setTimeout(newTimeout);
        assertEquals(newTimeout, tracker.getTimeout());
    }
}
