package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.Assert.*;

public class AbstractComponentTracker_removeStaleComponents_5_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker} for testing.
     */
    private static class TestTracker extends AbstractComponentTracker<String> {

        @Override
        protected String getComponentName(String component) {
            // In this test the component itself is its name.
            return component;
        }

        @Override
        protected String getComponent(String name) {
            // The component is the name itself.
            return name;
        }

        @Override
        protected ComponentAndTimestamp<String> getComponentAndTimestamp(String component) {
            // Not used in this test.
            return null;
        }
    }

    @Test
    public void testRemoveStaleComponents() throws Exception {
        TestTracker tracker = new TestTracker();

        // --------------------------------------------------------------------
        // Force the removal iteration to run regardless of the internal timing
        // --------------------------------------------------------------------
        setField(tracker, "removalIterationInterval", 0L);
        setField(tracker, "lastRemovalIterationTimestamp", 0L);

        long now = System.currentTimeMillis();

        // --------------------------------------------------------------
        // Populate the main component map with one stale and one fresh entry
        // --------------------------------------------------------------
        addComponentWithTimestamp(tracker, "stale", now - 10_000L); // stale
        addComponentWithTimestamp(tracker, "fresh", now);        // fresh

        // --------------------------------------------------------------
        // Populate the lingerers map with one stale and one fresh entry
        // --------------------------------------------------------------
        addLingererWithTimestamp(tracker, "lingerStale", now - 20_000L); // stale
        addLingererWithTimestamp(tracker, "lingerFresh", now);          // fresh

        // --------------------------------------------------------------------
        // Invoke the method under test
        // --------------------------------------------------------------------
        tracker.removeStaleComponents(now);

        // --------------------------------------------------------------------
        // Verify that stale entries have been removed and fresh ones kept
        // --------------------------------------------------------------------
        // Main map checks via public API
        assertNull("Stale component should have been removed", tracker.getComponent("stale"));
        assertEquals("Fresh component must remain", "fresh", tracker.getComponent("fresh"));

        // Direct map inspection for both main and lingerers maps
        @SuppressWarnings("unchecked")
        Map<String, AbstractComponentTracker.ComponentAndTimestamp<String>> components =
                (Map<String, AbstractComponentTracker.ComponentAndTimestamp<String>>) getField(tracker, "components");
        @SuppressWarnings("unchecked")
        Map<String, AbstractComponentTracker.ComponentAndTimestamp<String>> lingerers =
                (Map<String, AbstractComponentTracker.ComponentAndTimestamp<String>>) getField(tracker, "lingerers");

        assertFalse("Stale entry should be absent from main map", components.containsKey("stale"));
        assertTrue("Fresh entry must be present in main map", components.containsKey("fresh"));

        assertFalse("Stale entry should be absent from lingerers map", lingerers.containsKey("lingerStale"));
        assertTrue("Fresh entry must be present in lingerers map", lingerers.containsKey("lingerFresh"));
    }

    // ------------------------------------------------------------------------
    // Helper methods to manipulate private fields via reflection
    // ------------------------------------------------------------------------
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    private static Object getField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.get(target);
    }

    private static void addComponentWithTimestamp(TestTracker tracker, String name, long timestamp) throws Exception {
        @SuppressWarnings("unchecked")
        Map<String, AbstractComponentTracker.ComponentAndTimestamp<String>> components =
                (Map<String, AbstractComponentTracker.ComponentAndTimestamp<String>>) getField(tracker, "components");
        if (components == null) {
            components = new ConcurrentHashMap<>();
            setField(tracker, "components", components);
        }
        components.put(name, new AbstractComponentTracker.ComponentAndTimestamp<>(name, timestamp));
    }

    private static void addLingererWithTimestamp(TestTracker tracker, String name, long timestamp) throws Exception {
        @SuppressWarnings("unchecked")
        Map<String, AbstractComponentTracker.ComponentAndTimestamp<String>> lingerers =
                (Map<String, AbstractComponentTracker.ComponentAndTimestamp<String>>) getField(tracker, "lingerers");
        if (lingerers == null) {
            lingerers = new ConcurrentHashMap<>();
            setField(tracker, "lingerers", lingerers);
        }
        lingerers.put(name, new AbstractComponentTracker.ComponentAndTimestamp<>(name, timestamp));
    }
}
