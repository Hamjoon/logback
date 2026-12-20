package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link AbstractComponentTracker#removeStaleComponents(long)}.
 */
public class AbstractComponentTracker_removeStaleComponents_5_SDTest {

    /**
     * Minimal {@link Component} implementation used by the test.
     */
    private static class TestComponent implements Component {
        private String name;

        TestComponent(String name) {
            this.name = name;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public void setName(String name) {
            this.name = name;
        }
    }

    /**
     * Concrete implementation of {@link AbstractComponentTracker} that records
     * detached components so that we can assert that the detach hook is invoked.
     */
    private static class ComponentTracker extends AbstractComponentTracker<TestComponent> {
        private final List<TestComponent> detached = new ArrayList<>();

        @Override
        protected void detachComponent(TestComponent component) {
            detached.add(component);
        }

        // The abstract {@code isComponentStale} method is not used by
        // {@code removeStaleComponents} (the method works directly with the
        // timestamps stored in the map), but we must provide an implementation.
        @Override
        protected boolean isComponentStale(TestComponent component) {
            // Simple implementation – never considered stale here.
            // The real staleness logic is exercised via the timestamps we
            // manipulate in the test.
            return false;
        }

        List<TestComponent> getDetached() {
            return detached;
        }
    }

    @Test
    public void testRemoveStaleComponents() throws Exception {
        // Create tracker and add two components
        ComponentTracker tracker = new ComponentTracker();
        TestComponent fresh = new TestComponent("fresh");
        TestComponent stale = new TestComponent("stale");
        tracker.addComponent(fresh);
        tracker.addComponent(stale);

        // Access the internal map that holds timestamps
        Field mapField = AbstractComponentTracker.class.getDeclaredField("componentMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Long> componentMap = (Map<String, Long>) mapField.get(tracker);

        // Simulate timestamps:
        //   - "fresh" : now (i.e. not stale)
        //   - "stale" : now - (staleAge + 1) -> should be considered stale
        long now = System.currentTimeMillis();

        // Determine the stale age used by the tracker. If a custom age has been set,
        // we read the private field; otherwise we fall back to the default constant.
        long staleAge;
        try {
            Field staleField = AbstractComponentTracker.class.getDeclaredField("staleComponentAge");
            staleField.setAccessible(true);
            staleAge = (Long) staleField.get(tracker);
        } catch (NoSuchFieldException e) {
            // Fallback – use the default defined in CoreConstants if present,
            // otherwise assume 0 (meaning nothing would be stale without the
            // explicit manipulation we perform below).
            try {
                staleAge = CoreConstants.DEFAULT_MAX_AGE;
            } catch (Throwable t) {
                staleAge = 0L;
            }
        }

        // Adjust timestamps directly in the map
        componentMap.put("fresh", now);
        componentMap.put("stale", now - (staleAge + 1));

        // Invoke the method under test
        tracker.removeStaleComponents(now);

        // Verify that the stale component has been removed and detached
        assertNull("Stale component should have been removed", tracker.getComponent("stale"));
        assertTrue("Detached list should contain the stale component",
                tracker.getDetached().contains(stale));

        // Verify that the fresh component is still present and not detached
        assertEquals("Fresh component should still be present",
                fresh, tracker.getComponent("fresh"));
        assertFalse("Detached list should not contain the fresh component",
                tracker.getDetached().contains(fresh));

        // The internal map should now contain exactly one entry
        assertEquals("Only the fresh component should remain in the map",
                1, componentMap.size());
        assertTrue("Map should contain the fresh component",
                componentMap.containsKey("fresh"));
    }
}
