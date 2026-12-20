package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit test for {@link AbstractComponentTracker#setTimeout(long)}.
 * <p>
 * The test creates a minimal concrete subclass of {@link AbstractComponentTracker}
 * that exposes the protected {@code timeout} field via a public getter. The test
 * verifies that the default timeout is the constant defined in {@link CoreConstants}
 * and that invoking {@code setTimeout} updates the field accordingly.
 */
public class AbstractComponentTracker_setTimeout_9_STest {

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * required for instantiation in the test.
     */
    private static class TestTracker extends AbstractComponentTracker {

        /** Required abstract method – simply returns {@code component.toString()}. */
        @Override
        protected String getComponentName(Object component) {
            return component == null ? null : component.toString();
        }

        /** Exposes the protected {@code timeout} field for verification. */
        long getTimeout() {
            return this.timeout;
        }
    }

    @Test
    public void testSetTimeout() {
        // Arrange: create the tracker and verify the default timeout.
        TestTracker tracker = new TestTracker();
        assertEquals("Default timeout should match CoreConstants",
                CoreConstants.DEFAULT_COMPONENT_TRACKER_TIMEOUT,
                tracker.getTimeout());

        // Act: set a new timeout value.
        long newTimeout = 12345L;
        tracker.setTimeout(newTimeout);

        // Assert: the timeout field must reflect the new value.
        assertEquals("Timeout should be updated after setTimeout call",
                newTimeout,
                tracker.getTimeout());
    }
}
