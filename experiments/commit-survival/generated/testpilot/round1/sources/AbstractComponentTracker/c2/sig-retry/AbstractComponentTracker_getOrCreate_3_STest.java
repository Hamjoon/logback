package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_getOrCreate_3_STest {

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * that creates a simple String component for a given key.
     */
    private static class TestTracker extends AbstractComponentTracker<String> {
        @Override
        protected String newComponent(String key) {
            // The component is just a deterministic String based on the key.
            return "comp-" + key;
        }

        @Override
        protected boolean isComponentStale(String component) {
            // For the purpose of this test components never become stale.
            return false;
        }
    }

    @Test
    public void testGetOrCreate() {
        TestTracker tracker = new TestTracker();

        // First request for key "alpha" – a new component must be created.
        String first = tracker.getOrCreate("alpha", 1_000L);
        assertNotNull("Component should not be null on first creation", first);
        assertEquals("Component content must match the factory logic", "comp-alpha", first);

        // Second request for the same key – the same instance must be returned,
        // i.e. no new component is created.
        String second = tracker.getOrCreate("alpha", 2_000L);
        assertSame("Subsequent call with the same key must return the same instance", first, second);

        // A different key must result in a different component.
        String other = tracker.getOrCreate("beta", 3_000L);
        assertNotNull("Component for a new key must not be null", other);
        assertEquals("Component content must match the factory logic for the new key", "comp-beta", other);
        assertNotSame("Components for different keys must be distinct instances", first, other);
    }
}
