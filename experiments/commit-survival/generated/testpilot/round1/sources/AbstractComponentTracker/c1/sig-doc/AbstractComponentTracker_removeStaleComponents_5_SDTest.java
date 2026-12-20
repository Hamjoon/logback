package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractComponentTracker#removeStaleComponents(long)}.
 */
public class AbstractComponentTracker_removeStaleComponents_5_SDTest {

    /**
     * Concrete implementation of {@link AbstractComponentTracker} that records
     * detached components so that we can assert that the detach hook is invoked.
     */
    private static class StringTracker extends AbstractComponentTracker<String> {
        private final List<String> detached = new ArrayList<>();

        @Override
        protected void detachComponent(String component) {
            detached.add(component);
        }

        List<String> getDetached() {
            return detached;
        }
    }

    @Test
    public void testRemoveStaleComponents() throws Exception {
        // Create tracker and add two components
        StringTracker tracker = new StringTracker();
        tracker.addComponent("fresh");
        tracker.addComponent("stale");

        // Access the internal map that holds timestamps
        Field mapField = AbstractComponentTracker.class.getDeclaredField("componentMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Long> componentMap = (Map<String, Long>) mapField.get(tracker);

        // Simulate timestamps:
        //   - "fresh"   : now (i.e. not stale)
        //   - "stale"   : now - (staleAge + 1)  -> should be considered stale
        long now = System.currentTimeMillis();

        // Determine the stale age used by the tracker.  If a custom age has been set,
        // we read the private field; otherwise we fall back to the default constant.
        long staleAge;
        try {
            Field staleField = AbstractComponentTracker.class.getDeclaredField("staleComponentAge");
            staleField.setAccessible(true);
            staleAge = (Long) staleField.get(tracker);
        } catch (NoSuchFieldException e) {
            // Fallback – the default value used by AbstractComponentTracker
            staleAge = CoreConstants.DEFAULT_MAX_AGE;
        }

        // Adjust timestamps
        componentMap.put("fresh", now);
        componentMap.put("stale", now - (staleAge + 1));

        // Invoke the method under test
        tracker.removeStaleComponents(now);

        // Verify that the stale component has been removed and detached
        assertNull("Stale component should have been removed", tracker.getComponent("stale"));
        assertTrue("Detached list should contain the stale component",
                tracker.getDetached().contains("stale"));

        // Verify that the fresh component is still present and not detached
        assertEquals("Fresh component should still be present",
                "fresh", tracker.getComponent("fresh"));
        assertFalse("Detached list should not contain the fresh component",
                tracker.getDetached().contains("fresh"));

        // The internal map should now contain exactly one entry
        assertEquals("Only the fresh component should remain in the map",
                1, componentMap.size());
        assertTrue("Map should contain the fresh component",
                componentMap.containsKey("fresh"));
    }
}
