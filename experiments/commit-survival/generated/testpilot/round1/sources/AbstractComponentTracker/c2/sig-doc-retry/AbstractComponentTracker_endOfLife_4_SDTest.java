package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link AbstractComponentTracker#endOfLife(String)}.
 */
public class AbstractComponentTracker_endOfLife_4_SDTest {

    /**
     * Concrete implementation of {@link AbstractComponentTracker} used only for testing.
     * <p>
     * The abstract method {@code isComponentStale(Object)} is implemented trivially,
     * and the protected lifecycle methods are exposed via public wrappers so that the
     * test can invoke them directly.
     */
    private static final class TestTracker extends AbstractComponentTracker {
        @Override
        protected boolean isComponentStale(Object component) {
            // For the purpose of this test we never consider a component stale.
            return false;
        }

        /** Expose {@code startOfLife} for the test. */
        public void start(String key) {
            super.startOfLife(key);
        }

        /** Expose {@code endOfLife} for the test. */
        public void end(String key) {
            super.endOfLife(key);
        }
    }

    /**
     * Verifies that {@code endOfLife(String)} removes the start‑time entry for the
     * supplied key and records an end‑time that is not earlier than the start‑time.
     * Also checks that invoking {@code endOfLife} with an unknown key does not
     * create an end‑time entry.
     */
    @Test
    public void testEndOfLife() throws Exception {
        // Create a concrete instance of the abstract class.
        TestTracker tracker = new TestTracker();

        // --------------------------------------------------------------------
        // 1. Normal lifecycle: start → end
        // --------------------------------------------------------------------
        String key = "myComponent";

        // start the component (populates the startTimes map)
        tracker.start(key);

        // obtain the internal startTimes map via reflection
        @SuppressWarnings("unchecked")
        Map<String, Long> startTimes = (Map<String, Long>) getField(tracker, "startTimes");
        assertTrue("startTimes should contain the key after startOfLife", startTimes.containsKey(key));

        Long startTimestamp = startTimes.get(key);
        assertNotNull("Start timestamp must not be null", startTimestamp);

        // end the component
        tracker.end(key);

        // after endOfLife the startTimes entry must be gone
        assertFalse("startTimes should no longer contain the key after endOfLife", startTimes.containsKey(key));

        // obtain the internal endTimes map via reflection
        @SuppressWarnings("unchecked")
        Map<String, Long> endTimes = (Map<String, Long>) getField(tracker, "endTimes");
        assertTrue("endTimes should contain the key after endOfLife", endTimes.containsKey(key));

        Long endTimestamp = endTimes.get(key);
        assertNotNull("End timestamp must not be null", endTimestamp);
        assertTrue("End timestamp must be >= start timestamp", endTimestamp >= startTimestamp);

        // --------------------------------------------------------------------
        // 2. End‑of‑life for an unknown key must not create an entry
        // --------------------------------------------------------------------
        String unknownKey = "unknownComponent";

        // Ensure the unknown key is not present in either map before the call
        assertFalse(startTimes.containsKey(unknownKey));
        assertFalse(endTimes.containsKey(unknownKey));

        // Invoke endOfLife with an unknown key
        tracker.end(unknownKey);

        // Neither map should now contain the unknown key
        assertFalse("startTimes must still not contain the unknown key", startTimes.containsKey(unknownKey));
        assertFalse("endTimes must not contain the unknown key after endOfLife", endTimes.containsKey(unknownKey));
    }

    /**
     * Utility method to fetch a (possibly private) field value via reflection.
     *
     * @param target the object from which to read the field
     * @param name   the field name
     * @return the field value
     * @throws Exception if reflection fails
     */
    private static Object getField(Object target, String name) throws Exception {
        Field f = target.getClass().getDeclaredField(name);
        f.setAccessible(true);
        return f.get(target);
    }
}
