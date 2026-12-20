package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_getTimeout_8_STest {

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * required for the test.  The {@code isComponentStale} method is
     * implemented to always return {@code false} because the staleness
     * logic is irrelevant for the timeout‑related test.
     */
    private static class TestTracker extends AbstractComponentTracker {
        @Override
        public void add(Object component) {
            // no‑op – not needed for this test
        }

        @Override
        public void remove(Object component) {
            // no‑op – not needed for this test
        }

        @Override
        public void clear() {
            // no‑op – not needed for this test
        }

        @Override
        public boolean isComponentStale(Object component) {
            // For the purpose of this test the component is never stale.
            return false;
        }
    }

    @Test
    public void testGetTimeout() {
        TestTracker tracker = new TestTracker();

        // The default timeout defined by Logback is 60 000 ms.
        // Verify that the tracker returns this value before any change.
        long expectedDefault = 60_000L;
        assertEquals("Default timeout should match Logback's default",
                     expectedDefault, tracker.getTimeout());

        // Change the timeout and verify the getter reflects the new value.
        long newTimeout = 12_345L;
        tracker.setTimeout(newTimeout);
        assertEquals("Timeout should be updated after setTimeout()",
                     newTimeout, tracker.getTimeout());
    }
}
