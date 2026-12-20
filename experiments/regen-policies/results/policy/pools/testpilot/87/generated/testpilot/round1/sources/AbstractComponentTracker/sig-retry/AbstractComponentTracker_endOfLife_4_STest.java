package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractComponentTracker#endOfLife(String)}.
 */
public class AbstractComponentTracker_endOfLife_4_STest {

    /**
     * Concrete implementation of {@link AbstractComponentTracker} that
     * supplies the required abstract methods and exposes {@code startOfLife}
     * for the test.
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

        /** Expose the protected {@code startOfLife} method for the test. */
        public void register(String key, Object component) {
            startOfLife(key, component);
        }
    }

    @Test
    public void testEndOfLife() throws Exception {
        // Create a concrete instance of the abstract class.
        TestTracker tracker = new TestTracker();

        // Access the internal component map via reflection.
        Field mapField = AbstractComponentTracker.class.getDeclaredField("componentMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> componentMap = (Map<String, Object>) mapField.get(tracker);

        // Verify the map starts empty.
        assertTrue("Component map should be empty initially", componentMap.isEmpty());

        String key = "testKey";
        Object component = new Object();

        // Register a component.
        tracker.register(key, component);
        assertTrue("Component map should contain the key after startOfLife", componentMap.containsKey(key));

        // End the component's life.
        tracker.endOfLife(key);
        assertFalse("Component map should not contain the key after endOfLife", componentMap.containsKey(key));

        // Calling endOfLife again on the same key must be a no‑op and must not throw.
        tracker.endOfLife(key);
        assertTrue("Component map should remain empty after a second endOfLife call", componentMap.isEmpty());
    }
}
