package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.lang.reflect.Constructor;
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
        protected boolean isComponentStale(String component) {
            // Staleness is decided solely by the timestamps stored in the
            // ComponentAndTimestamp objects; this method is not used by the
            // removeStaleComponents implementation in the current Logback version.
            return false;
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
        Map<String, Object> components =
                (Map<String, Object>) getField(tracker, "components");
        @SuppressWarnings("unchecked")
        Map<String, Object> lingerers =
                (Map<String, Object>) getField(tracker, "lingerers");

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

    /**
     * Creates an instance of the (possibly non‑public) inner class
     * {@code AbstractComponentTracker$ComponentAndTimestamp} via reflection
     * and puts it into the {@code components} map.
     */
    private static void addComponentWithTimestamp(TestTracker tracker, String name, long timestamp) throws Exception {
        @SuppressWarnings("unchecked")
        Map<String, Object> components =
                (Map<String, Object>) getField(tracker, "components");
        if (components == null) {
            components = new ConcurrentHashMap<>();
            setField(tracker, "components", components);
        }
        Object cat = createComponentAndTimestampInstance(name, timestamp);
        components.put(name, cat);
    }

    /**
     * Same as {@link #addComponentWithTimestamp(TestTracker, String, long)} but for the
     * {@code lingerers} map.
     */
    private static void addLingererWithTimestamp(TestTracker tracker, String name, long timestamp) throws Exception {
        @SuppressWarnings("unchecked")
        Map<String, Object> lingerers =
                (Map<String, Object>) getField(tracker, "lingerers");
        if (lingerers == null) {
            lingerers = new ConcurrentHashMap<>();
            setField(tracker, "lingerers", lingerers);
        }
        Object cat = createComponentAndTimestampInstance(name, timestamp);
        lingerers.put(name, cat);
    }

    /**
     * Uses reflection to instantiate {@code AbstractComponentTracker$ComponentAndTimestamp}
     * (the exact inner‑class name may differ between Logback versions, so we look it up
     * dynamically).
     */
    private static Object createComponentAndTimestampInstance(Object component, long timestamp) throws Exception {
        // Find the inner class whose simple name contains "Component" and "Timestamp"
        Class<?> inner = null;
        for (Class<?> c : AbstractComponentTracker.class.getDeclaredClasses()) {
            String simple = c.getSimpleName();
            if (simple.contains("Component") && simple.contains("Timestamp")) {
                inner = c;
                break;
            }
        }
        if (inner == null) {
            throw new IllegalStateException("Unable to locate ComponentAndTimestamp inner class");
        }
        Constructor<?> ctor = inner.getDeclaredConstructor(Object.class, long.class);
        ctor.setAccessible(true);
        return ctor.newInstance(component, timestamp);
    }
}
