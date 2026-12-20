package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link AbstractComponentTracker#getOrCreate(String, long)}.
 */
public class AbstractComponentTracker_getOrCreate_3_STest {

    /**
     * Simple concrete implementation of {@link AbstractComponentTracker}
     * that creates a String component based on the key.
     */
    private static class TestTracker extends AbstractComponentTracker<String> {
        @Override
        protected String createComponent(String key) {
            // The component is just a string that identifies the key.
            return "component-" + key;
        }

        @Override
        protected boolean isComponentStale(String key) {
            // For the purpose of this test we never consider a component stale.
            return false;
        }
    }

    @Test
    public void testGetOrCreate() throws Exception {
        TestTracker tracker = new TestTracker();

        // First request for key "a" with timestamp 1000L
        String compA1 = tracker.getOrCreate("a", 1000L);
        // Second request for the same key with a newer timestamp 2000L
        String compA2 = tracker.getOrCreate("a", 2000L);
        // Request for a different key "b"
        String compB = tracker.getOrCreate("b", 500L);

        // The same key must return the same component instance
        assertSame("Same key should return the same component instance", compA1, compA2);
        // Different keys must return different component instances
        assertNotSame("Different keys should return different component instances", compA1, compB);

        // ---- Verify that the internal timestamp was updated correctly ----
        // The AbstractComponentTracker keeps a private map called "components".
        Field componentsField = AbstractComponentTracker.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, ?> componentsMap = (Map<String, ?>) componentsField.get(tracker);

        // Retrieve the internal entry for key "a"
        Object entryA = componentsMap.get("a");
        assertNotNull("Internal entry for key 'a' should exist", entryA);
        // The entry class has a field named "timestamp"
        Field tsFieldA = entryA.getClass().getDeclaredField("timestamp");
        tsFieldA.setAccessible(true);
        long tsA = (Long) tsFieldA.get(entryA);
        assertEquals("Timestamp for key 'a' should be the latest one supplied", 2000L, tsA);

        // Retrieve the internal entry for key "b"
        Object entryB = componentsMap.get("b");
        assertNotNull("Internal entry for key 'b' should exist", entryB);
        Field tsFieldB = entryB.getClass().getDeclaredField("timestamp");
        tsFieldB.setAccessible(true);
        long tsB = (Long) tsFieldB.get(entryB);
        assertEquals("Timestamp for key 'b' should match the supplied value", 500L, tsB);
    }
}
