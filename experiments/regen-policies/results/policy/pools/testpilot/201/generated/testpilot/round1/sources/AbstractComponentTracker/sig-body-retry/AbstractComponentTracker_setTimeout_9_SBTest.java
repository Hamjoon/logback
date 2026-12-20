package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractComponentTracker#setTimeout(long)}.
 */
public class AbstractComponentTracker_setTimeout_9_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * required for instantiation in the test.
     */
    private static class DummyTracker extends AbstractComponentTracker {
        // No‑op implementations – they are irrelevant for this test.

        @Override
        public void addComponent(Object component) {
            // no‑op
        }

        @Override
        public void removeComponent(Object component) {
            // no‑op
        }

        @Override
        public boolean isComponentStale(Object component) {
            // For the purpose of this test we can consider every component fresh.
            return false;
        }
    }

    @Test
    public void testSetTimeout() throws Exception {
        // Arrange: create a tracker and read the default timeout value.
        DummyTracker tracker = new DummyTracker();

        Field timeoutField = AbstractComponentTracker.class.getDeclaredField("timeout");
        timeoutField.setAccessible(true);
        long defaultTimeout = (Long) timeoutField.get(tracker);

        // The default timeout should be a non‑negative value (the exact value is
        // implementation‑specific, so we only check the sign).
        assertTrue("Default timeout should be non‑negative", defaultTimeout >= 0L);

        // Act: set a new timeout value.
        long newTimeout = 12_345L;
        tracker.setTimeout(newTimeout);

        // Assert: the internal timeout field reflects the new value.
        long actualTimeout = (Long) timeoutField.get(tracker);
        assertEquals("Timeout should be updated by setTimeout()", newTimeout, actualTimeout);
    }
}
