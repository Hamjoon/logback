package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractComponentTracker#setTimeout(long)}.
 * The test creates a concrete subclass of the abstract class,
 * invokes {@code setTimeout} and verifies that the private {@code timeout}
 * field is updated accordingly via reflection.
 */
public class AbstractComponentTracker_setTimeout_9_SBTest {

    /**
     * Simple concrete implementation of {@link AbstractComponentTracker}
     * required for instantiation.
     */
    private static class ConcreteTracker extends AbstractComponentTracker {
        @Override
        protected void start() {
            // no‑op for testing
        }

        @Override
        protected void stop() {
            // no‑op for testing
        }

        @Override
        protected void registerComponent(Object component) {
            // no‑op for testing
        }

        @Override
        protected void deregisterComponent(Object component) {
            // no‑op for testing
        }

        @Override
        protected boolean isComponentStale(Object component) {
            // For the purpose of this test we consider no component stale.
            return false;
        }
    }

    @Test
    public void testSetTimeout() throws Exception {
        // Arrange: create a tracker instance and a test timeout value
        ConcreteTracker tracker = new ConcreteTracker();
        long expectedTimeout = 12345L;

        // Act: set the timeout
        tracker.setTimeout(expectedTimeout);

        // Assert: use reflection to read the private 'timeout' field
        Field timeoutField = AbstractComponentTracker.class.getDeclaredField("timeout");
        timeoutField.setAccessible(true);
        long actualTimeout = timeoutField.getLong(tracker);

        assertEquals("The timeout field should be updated to the value passed to setTimeout",
                expectedTimeout, actualTimeout);
    }
}
