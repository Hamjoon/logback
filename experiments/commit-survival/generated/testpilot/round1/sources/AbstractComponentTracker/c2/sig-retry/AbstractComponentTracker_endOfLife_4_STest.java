package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link AbstractComponentTracker#endOfLife(String)}.
 */
public class AbstractComponentTracker_endOfLife_4_STest {

    /**
     * A concrete subclass that exposes the protected component map so that the test can
     * verify the internal state before and after {@code endOfLife}.
     */
    private static class TestTracker extends AbstractComponentTracker {

        /**
         * {@link AbstractComponentTracker} requires subclasses to define when a component
         * is considered stale. For the purpose of this test we never treat a component as
         * stale.
         */
        @Override
        protected boolean isComponentStale(Object component) {
            return false;
        }

        /** Expose the internal map for assertions. */
        Map<String, Object> getComponentMap() {
            return componentMap;
        }

        /** Expose the protected {@code startOfLife} method so the test can register a component. */
        void startOfLife(String key, Object component) {
            super.startOfLife(key, component);
        }
    }

    @Test
    public void testEndOfLife() {
        // Arrange
        TestTracker tracker = new TestTracker();
        String key = "testKey";
        Object component = new Object();

        // Register a component so that the internal map contains the key.
        tracker.startOfLife(key, component);
        assertTrue("Component map should contain the key after startOfLife",
                tracker.getComponentMap().containsKey(key));
        assertEquals("Map size should be 1 after registration", 1, tracker.getComponentMap().size());

        // Act: remove the component via endOfLife.
        tracker.endOfLife(key);

        // Assert: the key must have been removed and the map empty.
        assertFalse("Component map should not contain the key after endOfLife",
                tracker.getComponentMap().containsKey(key));
        assertEquals("Map size should be 0 after endOfLife", 0, tracker.getComponentMap().size());

        // Act & Assert: calling endOfLife with a non‑existent key must be a no‑op and must not throw.
        try {
            tracker.endOfLife("nonExistentKey");
        } catch (Exception e) {
            fail("endOfLife should not throw when the key does not exist: " + e);
        }
    }
}
