package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link AbstractComponentTracker#getOrCreate(String, long)}.
 */
public class AbstractComponentTracker_getOrCreate_3_SBDTest {

    /**
     * Concrete tracker used for the test. It creates a simple String component,
     * never treats a component as stale, and exposes the stored timestamp via
     * reflection.
     */
    private static class TestTracker extends AbstractComponentTracker<String> {

        @Override
        protected String buildComponent(String key) {
            // simple deterministic component
            return "comp-" + key;
        }

        @Override
        protected boolean isComponentStale(String key) {
            // For the purpose of this test we never consider a component stale.
            return false;
        }

        /**
         * Returns the timestamp stored for the given key in the internal liveMap.
         */
        long getTimestamp(String key) {
            try {
                Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
                liveMapField.setAccessible(true);
                @SuppressWarnings("unchecked")
                Map<String, ?> liveMap = (Map<String, ?>) liveMapField.get(this);
                Object entry = liveMap.get(key);
                if (entry == null) {
                    throw new IllegalArgumentException("No entry for key: " + key);
                }
                Field tsField = entry.getClass().getDeclaredField("timestamp");
                tsField.setAccessible(true);
                return (Long) tsField.get(entry);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testGetOrCreate() {
        TestTracker tracker = new TestTracker();

        // first call – component should be created and timestamp stored
        String compAlpha1 = tracker.getOrCreate("alpha", 100L);
        assertEquals("comp-alpha", compAlpha1);
        assertEquals(100L, tracker.getTimestamp("alpha"));

        // second call with same key – should return the same instance and update timestamp
        String compAlpha2 = tracker.getOrCreate("alpha", 200L);
        assertSame("Component instance must be reused for the same key", compAlpha1, compAlpha2);
        assertEquals(200L, tracker.getTimestamp("alpha"));

        // a different key – a new component must be created
        String compBeta = tracker.getOrCreate("beta", 300L);
        assertEquals("comp-beta", compBeta);
        assertNotSame("Different keys must yield different component instances", compAlpha1, compBeta);
        assertEquals(300L, tracker.getTimestamp("beta"));
    }
}
