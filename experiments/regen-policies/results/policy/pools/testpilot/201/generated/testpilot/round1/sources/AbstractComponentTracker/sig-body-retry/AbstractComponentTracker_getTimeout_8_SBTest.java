package ch.qos.logback.core.spi;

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

        /** Constructor that sets the timeout to a specific value. */
        DummyTracker(long timeout) {
            // The {@code timeout} field is protected in AbstractComponentTracker,
            // so we can assign it directly.
            this.timeout = timeout;
        }

        /** No‑arg constructor that leaves the timeout at its default initialization. */
        DummyTracker() {
            // No explicit assignment – the field keeps the default value defined in
            // AbstractComponentTracker.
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

        @Override
        public boolean isComponentStale(Object component) {
            // no‑op – for this test we simply say components are never stale.
            return false;
        }
    }

    @Test
    public void testGetTimeout() {
        // Verify that the value supplied to the concrete subclass is returned unchanged.
        long expectedTimeout = 12_345L;
        DummyTracker tracker = new DummyTracker(expectedTimeout);
        assertEquals("getTimeout() should return the timeout value set in the subclass",
                expectedTimeout, tracker.getTimeout());

        // Verify that a tracker created with the no‑arg constructor returns the default timeout.
        DummyTracker defaultTracker = new DummyTracker();
        long defaultTimeout = defaultTracker.getTimeout();

        // The default timeout should be a non‑negative value (the exact value is defined by
        // AbstractComponentTracker and may vary between Logback versions).
        assertTrue("Default timeout should be non‑negative", defaultTimeout >= 0);
    }
}
