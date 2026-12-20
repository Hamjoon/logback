package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Unit test for {@link AbstractComponentTracker#getOrCreate(String, long)}.
 */
public class AbstractComponentTracker_getOrCreate_3_SBDTest {

    /**
     * Simple component class used for testing – it just stores the key it was created with.
     */
    static class TestComponent {
        private final String key;

        TestComponent(String key) {
            this.key = key;
        }

        String getKey() {
            return key;
        }
    }

    /**
     * Concrete implementation of {@link AbstractComponentTracker} that works with {@link TestComponent}.
     * It exposes the protected {@code liveMap} so the test can inspect the internal {@code Entry}.
     */
    static class TestTracker extends AbstractComponentTracker<TestComponent> {

        @Override
        protected TestComponent buildComponent(String key) {
            // each call creates a distinct instance so identity can be verified
            return new TestComponent(key);
        }

        @Override
        protected Entry<TestComponent> getFromEitherMap(String key) {
            // look first in the live map, then in the dead map (if any)
            Entry<TestComponent> e = liveMap.get(key);
            if (e == null) {
                e = deadMap.get(key);
            }
            return e;
        }

        /**
         * Expose the live map for test inspection.
         */
        Map<String, Entry<TestComponent>> getLiveMap() {
            return liveMap;
        }
    }

    @Test
    public void testGetOrCreate() {
        TestTracker tracker = new TestTracker();

        // First call – entry does not exist, a new component should be created
        TestComponent comp1 = tracker.getOrCreate("alpha", 1_000L);
        assertNotNull("Component should not be null on first creation", comp1);
        assertEquals("Component key should match the supplied key", "alpha", comp1.getKey());

        // Verify that the entry is stored in the live map with the correct timestamp
        AbstractComponentTracker.Entry<TestComponent> entry = tracker.getLiveMap().get("alpha");
        assertNotNull("Entry should be present in liveMap after creation", entry);
        assertEquals("Timestamp should be set to the supplied value", 1_000L, entry.timestamp);

        // Second call with the same key – should return the same component instance
        TestComponent comp2 = tracker.getOrCreate("alpha", 2_000L);
        assertSame("Subsequent call with same key must return the same component instance", comp1, comp2);

        // Timestamp must have been updated
        assertEquals("Timestamp should be updated on subsequent getOrCreate", 2_000L, entry.timestamp);

        // A different key must result in a new component
        TestComponent comp3 = tracker.getOrCreate("beta", 3_000L);
        assertNotNull("Component for a new key should not be null", comp3);
        assertNotSame("Component for a different key must be a different instance", comp1, comp3);
        assertEquals("Component key for new entry must match", "beta", comp3.getKey());

        // Verify its entry as well
        AbstractComponentTracker.Entry<TestComponent> entryBeta = tracker.getLiveMap().get("beta");
        assertNotNull("Entry for new key should be present", entryBeta);
        assertEquals("Timestamp for new entry should be set correctly", 3_000L, entryBeta.timestamp);
    }
}
