package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_getOrCreate_3_SDTest {

    /**
     * A minimal concrete implementation of {@link AbstractComponentTracker}
     * that creates a simple {@link Object} instance for each key and records
     * how many times the creation method is invoked.
     */
    private static class TestTracker extends AbstractComponentTracker<Object> {
        private int createCount = 0;

        @Override
        protected Object createComponent(String key) {
            createCount++;
            // the actual component does not matter – we just need a distinct object
            return new Object();
        }

        @Override
        protected boolean isComponentStale(Object component) {
            // For this test components never become stale
            return false;
        }

        int getCreateCount() {
            return createCount;
        }
    }

    @Test
    public void testGetOrCreate() {
        TestTracker tracker = new TestTracker();

        // first call – component must be created
        Object first = tracker.getOrCreate("myKey", 100L);
        assertNotNull("Component should not be null on first creation", first);
        assertEquals("createComponent should have been called exactly once", 1, tracker.getCreateCount());

        // second call with the same key – should return the same instance, no new creation
        Object second = tracker.getOrCreate("myKey", 200L);
        assertSame("Subsequent call with same key must return the same component", first, second);
        assertEquals("createComponent must not be called again for the same key", 1, tracker.getCreateCount());

        // third call with a different key – a new component must be created
        Object third = tracker.getOrCreate("otherKey", 300L);
        assertNotNull("Component for a new key should be created", third);
        assertNotSame("Component for a different key must be a different instance", first, third);
        assertEquals("createComponent should have been called twice in total", 2, tracker.getCreateCount());
    }
}
