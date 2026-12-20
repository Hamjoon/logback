package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_endOfLife_4_SDTest {

    /**
     * Concrete implementation of {@link AbstractComponentTracker} that
     * simply returns the {@code toString()} representation of the component
     * for logging purposes.  It also exposes the protected {@code components}
     * map size for verification.
     */
    private static class TestTracker extends AbstractComponentTracker {

        @Override
        protected String getComponentName(Object component) {
            return component == null ? "null" : component.toString();
        }

        @Override
        protected boolean isComponentStale(Object component) {
            // For the purpose of this test we never consider a component stale.
            return false;
        }

        /** Returns the number of components currently tracked. */
        int trackedCount() {
            return components.size();
        }
    }

    @Test
    public void testEndOfLife() {
        TestTracker tracker = new TestTracker();

        // 1. Register a component and verify it is tracked.
        String key = "myKey";
        String component = "myComponent";
        tracker.startOfLife(key, component);
        assertEquals("Component should be tracked after startOfLife", 1, tracker.trackedCount());

        // 2. End of life for the registered key – it should be removed.
        tracker.endOfLife(key);
        assertEquals("Component should be removed after endOfLife", 0, tracker.trackedCount());

        // 3. Calling endOfLife again for the same key must be a no‑op and must not throw.
        tracker.endOfLife(key);
        assertEquals("Calling endOfLife on a non‑existent key must leave state unchanged", 0, tracker.trackedCount());
    }
}
