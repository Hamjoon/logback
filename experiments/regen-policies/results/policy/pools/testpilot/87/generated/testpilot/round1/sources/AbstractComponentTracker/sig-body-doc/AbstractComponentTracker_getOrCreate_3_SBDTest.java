package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractComponentTracker_getOrCreate_3_SBDTest {

    /**
     * Concrete implementation of {@link AbstractComponentTracker} for testing.
     * The component type is {@link String}. The component is simply the
     * concatenation of the literal "component-" and the supplied key.
     */
    private static class TestTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // simple deterministic component
            return "component-" + key;
        }

        @Override
        protected Entry<String> getFromEitherMap(String key) {
            // only the live map is used in this test scenario
            return liveMap.get(key);
        }

        /**
         * Helper to expose the timestamp stored for a given key.
         *
         * @param key the component key
         * @return the timestamp associated with the entry, or -1 if none
         */
        long getTimestamp(String key) {
            Entry<String> entry = liveMap.get(key);
            return entry == null ? -1L : entry.timestamp;
        }
    }

    @Test
    public void testGetOrCreate() {
        TestTracker tracker = new TestTracker();

        String key = "testKey";
        long ts1 = 1000L;

        // first call creates a new component
        String comp1 = tracker.getOrCreate(key, ts1);
        assertEquals("component-" + key, comp1);
        assertEquals(ts1, tracker.getTimestamp(key));

        // calling again with the same timestamp must return the same instance
        String compAgain = tracker.getOrCreate(key, ts1);
        assertSame("Component should be reused for the same key", comp1, compAgain);
        assertEquals(ts1, tracker.getTimestamp(key));

        // calling with a newer timestamp must update the stored timestamp
        long ts2 = 2000L;
        String comp2 = tracker.getOrCreate(key, ts2);
        assertSame("Component instance must stay the same after timestamp update", comp1, comp2);
        assertEquals("Timestamp must be updated to the latest value", ts2, tracker.getTimestamp(key));

        // a different key must result in a distinct component
        String otherKey = "otherKey";
        String compOther = tracker.getOrCreate(otherKey, 3000L);
        assertNotSame("Different keys must yield different component instances", comp1, compOther);
        assertEquals("component-" + otherKey, compOther);
        assertEquals(3000L, tracker.getTimestamp(otherKey));
    }
}
