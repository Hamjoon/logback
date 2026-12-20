package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractComponentTracker#getOrCreate(String, long)}.
 */
public class AbstractComponentTracker_getOrCreate_3_SBTest {

    /**
     * Verifies that a component is created on first request, that subsequent
     * calls with the same key return the same instance and only update the
     * timestamp, and that a different key results in a new component.
     */
    @Test
    public void testGetOrCreate() {
        // Create a spy of a concrete tracker implementation
        TestTracker tracker = Mockito.spy(new TestTracker());

        // First call – component must be created
        String compA1 = tracker.getOrCreate("alpha", 100L);
        assertEquals("alpha-component", compA1);
        // buildComponent should have been invoked exactly once for "alpha"
        Mockito.verify(tracker, Mockito.times(1)).buildComponent("alpha");

        // Second call with the same key – should return the same instance
        String compA2 = tracker.getOrCreate("alpha", 200L);
        assertSame("Subsequent call must return the same component instance", compA1, compA2);
        // buildComponent must not be called again for the same key
        Mockito.verify(tracker, Mockito.times(1)).buildComponent("alpha");

        // Call with a different key – a new component must be created
        String compB = tracker.getOrCreate("beta", 300L);
        assertEquals("beta-component", compB);
        assertNotSame("Component for a different key must be distinct", compA1, compB);
        // buildComponent should have been called once for "beta"
        Mockito.verify(tracker, Mockito.times(1)).buildComponent("beta");
    }

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * that creates a simple String component.
     */
    private static class TestTracker extends AbstractComponentTracker<String> {
        @Override
        protected String buildComponent(String key) {
            // The component is just the key suffixed with a constant string.
            return key + "-component";
        }

        @Override
        protected boolean isComponentStale(String key) {
            // For the purpose of this test components never become stale.
            return false;
        }
    }
}
