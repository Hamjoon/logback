package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link AbstractComponentTracker#getOrCreate(String, long)}.
 * The test verifies that:
 * <ul>
 *   <li>A component is created on the first call for a given key.</li>
 *   <li>The same component instance is returned on subsequent calls for the same key.</li>
 *   <li>A new component is created for a different key.</li>
 *   <li>The stored timestamp is updated on each call.</li>
 * </ul>
 */
public class AbstractComponentTracker_getOrCreate_3_STest {

    /**
     * Simple concrete implementation of {@link AbstractComponentTracker}
     * that creates a String component and records how many times the
     * {@code newComponent} method has been invoked.
     */
    private static class StringTracker extends AbstractComponentTracker<String> {
        int creationCount = 0;

        @Override
        protected String newComponent(String key) {
            creationCount++;
            return "component-" + key;
        }

        /**
         * In this test we never consider a component stale, so we always
         * return {@code false}.
         */
        @Override
        protected boolean isComponentStale(String key) {
            return false;
        }

        /**
         * No special reset logic is required for the simple String component.
         */
        @Override
        protected void resetComponent(String key, String component) {
            // no‑op
        }

        /** Exposes the internal map for verification via reflection. */
        @SuppressWarnings("unchecked")
        Map<String, ?> getComponentMap() throws Exception {
            Field mapField = AbstractComponentTracker.class.getDeclaredField("componentMap");
            mapField.setAccessible(true);
            return (Map<String, ?>) mapField.get(this);
        }

        /** Retrieves the timestamp stored for a given key via reflection. */
        long getTimestamp(String key) throws Exception {
            Object entry = getComponentMap().get(key);
            Field tsField = entry.getClass().getDeclaredField("timestamp");
            tsField.setAccessible(true);
            return (long) tsField.get(entry);
        }
    }

    @Test
    public void testGetOrCreate() throws Exception {
        StringTracker tracker = new StringTracker();

        long ts1 = 1_000L;
        String compA1 = tracker.getOrCreate("A", ts1);
        assertEquals("component-A", compA1);
        assertEquals(1, tracker.creationCount);
        assertEquals(ts1, tracker.getTimestamp("A"));

        // Same key, later timestamp – should return same instance and update timestamp
        long ts2 = ts1 + 500;
        String compA2 = tracker.getOrCreate("A", ts2);
        assertSame("Same key must return the same component instance", compA1, compA2);
        assertEquals(1, tracker.creationCount); // no new creation
        assertEquals(ts2, tracker.getTimestamp("A"));

        // Different key – new component must be created
        long ts3 = ts2 + 200;
        String compB = tracker.getOrCreate("B", ts3);
        assertEquals("component-B", compB);
        assertEquals(2, tracker.creationCount);
        assertEquals(ts3, tracker.getTimestamp("B"));
    }
}
