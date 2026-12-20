package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit test for {@link AbstractComponentTracker#getTimeout()}.
 *
 * <p>This test provides a minimal concrete implementation of the abstract
 * {@link AbstractComponentTracker} class (named {@code DummyTracker}) that
 * implements the required {@code isComponentStale(Object)} method. The test
 * verifies that the default timeout is the expected Logback default (60 000 ms)
 * and that the timeout can be changed via {@code setTimeout(long)}.</p>
 */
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

        @Override
        protected boolean isComponentStale(Object component) {
            // For the purpose of this test the staleness check is irrelevant.
            // Returning {@code false} keeps the component alive indefinitely.
            return false;
        }
    }

    @Test
    public void testGetTimeout() {
        DummyTracker tracker = new DummyTracker();

        // Verify the default timeout matches Logback's default (60 000 ms).
        final long EXPECTED_DEFAULT_TIMEOUT = 60_000L; // CoreConstants.DEFAULT_RESCAN_PERIOD
        assertEquals(EXPECTED_DEFAULT_TIMEOUT, tracker.getTimeout());

        // Change the timeout and verify the getter reflects the new value.
        long newTimeout = 12_345L;
        tracker.setTimeout(newTimeout);
        assertEquals(newTimeout, tracker.getTimeout());
    }
}
