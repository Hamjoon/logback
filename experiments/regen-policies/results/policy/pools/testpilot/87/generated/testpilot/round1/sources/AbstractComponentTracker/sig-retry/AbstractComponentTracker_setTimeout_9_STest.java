package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit test for {@link AbstractComponentTracker#setTimeout(long)}.
 *
 * <p>The test creates a minimal concrete subclass of {@link AbstractComponentTracker}
 * that implements the required abstract methods. It verifies that the default
 * timeout is a positive value (the exact constant may differ between Logback
 * versions) and that invoking {@code setTimeout} updates the timeout correctly.
 */
public class AbstractComponentTracker_setTimeout_9_STest {

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * required for instantiation in the test.
     */
    private static class TestTracker extends AbstractComponentTracker {

        @Override
        protected String getComponentName(Object component) {
            return component == null ? null : component.toString();
        }

        @Override
        protected boolean isComponentStale(Object component) {
            // For the purpose of this test we never consider a component stale.
            return false;
        }
    }

    @Test
    public void testSetTimeout() {
        // Arrange: create the tracker and verify the default timeout.
        TestTracker tracker = new TestTracker();

        // The exact default value may vary between Logback releases, but it
        // should be a positive number.
        assertTrue("Default timeout should be positive",
                tracker.getTimeout() > 0);

        // Act: set a new timeout value.
        long newTimeout = 12345L;
        tracker.setTimeout(newTimeout);

        // Assert: the timeout field must reflect the new value.
        assertEquals("Timeout should be updated after setTimeout call",
                newTimeout,
                tracker.getTimeout());
    }
}
