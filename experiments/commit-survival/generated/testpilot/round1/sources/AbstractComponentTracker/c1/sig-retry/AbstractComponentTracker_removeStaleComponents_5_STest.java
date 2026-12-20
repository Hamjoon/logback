package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests the {@link AbstractComponentTracker#removeStaleComponents(long)} method.
 *
 * The test creates a concrete instance of {@link AbstractComponentTracker},
 * injects two dummy components with timestamps – one that is older than the
 * stale‑threshold (one day) and one that is newer – and then verifies that
 * only the stale component is removed after invoking {@code removeStaleComponents}.
 */
public class AbstractComponentTracker_removeStaleComponents_5_STest {

    @Test
    public void testRemoveStaleComponents() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a concrete instance of AbstractComponentTracker.
        //    The class is abstract, so we provide a minimal implementation of
        //    the required abstract method.
        // --------------------------------------------------------------------
        AbstractComponentTracker tracker = new AbstractComponentTracker() {
            @Override
            protected boolean isComponentStale(Object component) {
                // The default implementation of removeStaleComponents does not
                // rely on this method, so we can safely return false here.
                // (If a future Logback version uses it, the logic below will
                // still work because we only care about timestamp‑based
                // removal in this test.)
                return false;
            }
        };

        // --------------------------------------------------------------------
        // 2. Obtain the internal map that holds the components and their
        //    registration timestamps.  The field name differs between Logback
        //    releases (it has been called either "componentMap" or "components").
        // --------------------------------------------------------------------
        Field mapField;
        try {
            mapField = AbstractComponentTracker.class.getDeclaredField("componentMap");
        } catch (NoSuchFieldException e) {
            mapField = AbstractComponentTracker.class.getDeclaredField("components");
        }
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Long> componentMap = (Map<Object, Long>) mapField.get(tracker);

        // --------------------------------------------------------------------
        // 3. Prepare two dummy components with timestamps:
        //      - staleComponent : timestamp older than one day + 1 second.
        //      - freshComponent : timestamp newer than one day - 1 second.
        // --------------------------------------------------------------------
        long now = System.currentTimeMillis();
        long staleTimestamp = now - CoreConstants.MILLIS_IN_ONE_DAY - 1_000L; // definitely stale
        long freshTimestamp = now - CoreConstants.MILLIS_IN_ONE_DAY + 1_000L; // still within the valid window

        Object staleComponent = new Object();
        Object freshComponent = new Object();

        componentMap.put(staleComponent, staleTimestamp);
        componentMap.put(freshComponent, freshTimestamp);

        // Sanity check before removal
        assertEquals("Pre‑condition: map should contain two entries", 2, componentMap.size());
        assertTrue(componentMap.containsKey(staleComponent));
        assertTrue(componentMap.containsKey(freshComponent));

        // --------------------------------------------------------------------
        // 4. Invoke the method under test.
        // --------------------------------------------------------------------
        tracker.removeStaleComponents(now);

        // --------------------------------------------------------------------
        // 5. Verify that only the stale component has been removed.
        // --------------------------------------------------------------------
        assertEquals("Only the fresh component should remain", 1, componentMap.size());
        assertFalse("Stale component must have been removed", componentMap.containsKey(staleComponent));
        assertTrue("Fresh component must still be present", componentMap.containsKey(freshComponent));
    }
}
