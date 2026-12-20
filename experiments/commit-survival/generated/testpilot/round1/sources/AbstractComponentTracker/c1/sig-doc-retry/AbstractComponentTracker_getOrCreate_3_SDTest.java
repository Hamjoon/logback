package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractComponentTracker#getOrCreate(String, long)}.
 */
public class AbstractComponentTracker_getOrCreate_3_SDTest {

    @Test
    public void testGetOrCreate() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a concrete tracker that produces a simple String component.
        // -----------------------------------------------------------------
        AbstractComponentTracker<Object> tracker = new AbstractComponentTracker<Object>() {
            @Override
            protected Object createComponent(String key) {
                // each key maps to a distinct String instance
                return new String("component-" + key);
            }

            @Override
            protected boolean isComponentStale(Object component) {
                // For the purpose of this test we never consider a component stale
                // based on its own state; stale‑ness is driven solely by the
                // timestamp logic inside AbstractComponentTracker.
                return false;
            }
        };

        // -----------------------------------------------------------------
        // 2. First call – a new component must be created.
        // -----------------------------------------------------------------
        Object compA1 = tracker.getOrCreate("a", 100L);
        assertNotNull("First component for key 'a' must not be null", compA1);
        assertEquals("component-a", compA1);

        // -----------------------------------------------------------------
        // 3. Second call with the same key – the same instance must be returned.
        // -----------------------------------------------------------------
        Object compA2 = tracker.getOrCreate("a", 200L);
        assertSame("Subsequent call with same key must return the same instance", compA1, compA2);

        // -----------------------------------------------------------------
        // 4. Call with a different key – a new component must be created.
        // -----------------------------------------------------------------
        Object compB = tracker.getOrCreate("b", 200L);
        assertNotNull("Component for key 'b' must not be null", compB);
        assertEquals("component-b", compB);
        assertNotSame("Component for a different key must be a different instance", compA1, compB);

        // -----------------------------------------------------------------
        // 5. Verify stale‑entry removal logic.
        //    The default maxAge is 0 (no cleanup). We force a small maxAge
        //    via reflection so that entries older than 50 ms are purged.
        // -----------------------------------------------------------------
        Field maxAgeField = AbstractComponentTracker.class.getDeclaredField("maxAge");
        maxAgeField.setAccessible(true);
        maxAgeField.setLong(tracker, 50L); // set maxAge to 50 ms

        // At this point the entry for key "a" has timestamp 200.
        // We invoke getOrCreate with a timestamp far enough in the future
        // (e.g., 300) so that (300 - 200) > maxAge and the entry should be
        // considered stale and removed.
        Object compA3 = tracker.getOrCreate("a", 300L);
        assertNotSame("Stale entry must be removed and a new component created", compA1, compA3);
        assertEquals("component-a", compA3);
    }
}
