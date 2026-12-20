package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractComponentTracker#removeStaleComponents(long)}.
 * The test creates a concrete tracker, injects a stale component by
 * manipulating its timestamp via reflection and verifies that the stale
 * component is removed while a fresh component remains.
 */
public class AbstractComponentTracker_removeStaleComponents_5_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * that tracks {@link String} components.
     */
    private static class StringTracker extends AbstractComponentTracker<String> {
        public StringTracker() {
            super();
        }
    }

    @Test
    public void testRemoveStaleComponents() throws Exception {
        // ------------------------------------------------------------
        // 1. Set‑up a tracker and add two components: one that will be
        //    stale and one that will stay fresh.
        // ------------------------------------------------------------
        StringTracker tracker = new StringTracker();

        String staleKey = "staleComponent";
        String freshKey = "freshComponent";

        tracker.addComponent(staleKey, staleKey);
        tracker.addComponent(freshKey, freshKey);

        // ------------------------------------------------------------
        // 2. Force the timestamp of the stale component to be older than
        //    the configured stale age.
        // ------------------------------------------------------------
        long now = System.currentTimeMillis();
        long staleAge = CoreConstants.MILLIS_IN_ONE_HOUR; // default stale age

        // Access the protected componentMap field.
        Field componentMapField = AbstractComponentTracker.class.getDeclaredField("componentMap");
        componentMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> componentMap = (Map<String, Object>) componentMapField.get(tracker);

        // Retrieve the internal entry for the stale component.
        Object staleEntry = componentMap.get(staleKey);
        assertNotNull("Stale entry should be present before manipulation", staleEntry);

        // The entry class has a 'timestamp' field; set it to an old value.
        Field timestampField = staleEntry.getClass().getDeclaredField("timestamp");
        timestampField.setAccessible(true);
        timestampField.setLong(staleEntry, now - staleAge - 1_000L); // definitely stale

        // ------------------------------------------------------------
        // 3. Invoke the method under test.
        // ------------------------------------------------------------
        tracker.removeStaleComponents(now);

        // ------------------------------------------------------------
        // 4. Verify that the stale component has been removed while the
        //    fresh component is still available.
        // ------------------------------------------------------------
        assertNull("Stale component should have been removed", tracker.getComponent(staleKey));
        assertNotNull("Fresh component must remain", tracker.getComponent(freshKey));
    }
}
