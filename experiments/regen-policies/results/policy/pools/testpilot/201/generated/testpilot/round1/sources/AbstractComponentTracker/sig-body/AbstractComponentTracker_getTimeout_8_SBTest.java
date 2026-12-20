package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link AbstractComponentTracker#getTimeout()}.
 */
public class AbstractComponentTracker_getTimeout_8_SBTest {

    /**
     * Simple concrete subclass of {@link AbstractComponentTracker} that allows us to set the
     * {@code timeout} field via a constructor. The abstract methods are implemented as no‑ops
     * because they are irrelevant for the {@code getTimeout()} test.
     */
    private static class DummyTracker extends AbstractComponentTracker {
        DummyTracker(long timeout) {
            // The {@code timeout} field is protected in AbstractComponentTracker,
            // so we can assign it directly.
            this.timeout = timeout;
        }

        @Override
        public void addComponent(Object component) {
            // no‑op
        }

        @Override
        public void removeComponent(Object component) {
            // no‑op
        }

        @Override
        public Object getComponent(String name) {
            // no‑op
            return null;
        }
    }

    @Test
    public void testGetTimeout() {
        // Verify that the value supplied to the concrete subclass is returned unchanged.
        long expectedTimeout = 12_345L;
        DummyTracker tracker = new DummyTracker(expectedTimeout);
        assertEquals("getTimeout() should return the timeout value set in the subclass",
                expectedTimeout, tracker.getTimeout());

        // Additionally, confirm that the default timeout defined by CoreConstants is used
        // when the field is left at its default initialization.
        DummyTracker defaultTracker = new DummyTracker(CoreConstants.DEFAULT_TIMEOUT_MILLIS);
        assertEquals("getTimeout() should return CoreConstants.DEFAULT_TIMEOUT_MILLIS when that value is set",
                CoreConstants.DEFAULT_TIMEOUT_MILLIS, defaultTracker.getTimeout());
    }
}
