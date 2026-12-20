package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_getTimeout_8_STest {

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * required for testing the {@code getTimeout()} method.
     */
    static class DummyTracker extends AbstractComponentTracker {
        @Override
        protected String getComponentName(Object component) {
            // Simple implementation sufficient for the abstract contract.
            return component == null ? null : component.toString();
        }
    }

    @Test
    public void testGetTimeout() {
        DummyTracker tracker = new DummyTracker();

        // Verify the default timeout matches the constant defined by Logback.
        assertEquals(CoreConstants.DEFAULT_RESCAN_PERIOD, tracker.getTimeout());

        // Change the timeout and verify the getter reflects the new value.
        long newTimeout = 12_345L;
        tracker.setTimeout(newTimeout);
        assertEquals(newTimeout, tracker.getTimeout());
    }
}
