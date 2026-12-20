package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class AbstractComponentTracker_removeStaleComponents_5_STest {

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * that defines the staleness logic and exposes {@code addComponent}
     * for the test.
     */
    private static class TestTracker extends AbstractComponentTracker<Object> {

        /** expose the protected {@code addComponent} method */
        @Override
        public void addComponent(Object component) {
            super.addComponent(component);
        }

        /** no‑op – we only care about removal, not about the callback */
        @Override
        protected void componentRemoved(Object component) {
            // no‑op for the test
        }

        /** a component is stale when its stored timestamp is older than 5 minutes */
        @Override
        protected boolean isComponentStale(Object component, long now) {
            Map<Object, Long> components = getComponentsMap();
            Long ts = components.get(component);
            if (ts == null) {
                return false;
            }
            // 5 minutes expressed in milliseconds
            long fiveMinutes = 5L * CoreConstants.ONE_MINUTE;
            return now - ts > fiveMinutes;
        }

        /** helper to obtain the private {@code components} map via reflection */
        @SuppressWarnings("unchecked")
        private Map<Object, Long> getComponentsMap() {
            try {
                Field f = AbstractComponentTracker.class.getDeclaredField("components");
                f.setAccessible(true);
                return (Map<Object, Long>) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
    }

    @Test
    public void testRemoveStaleComponents() throws Exception {
        // Arrange – create tracker and two dummy components
        TestTracker tracker = new TestTracker();
        Object staleComponent = new Object();
        Object freshComponent = new Object();

        // Add both components; the tracker records the current time for each
        tracker.addComponent(staleComponent);
        tracker.addComponent(freshComponent);

        // Obtain the internal map that holds component → timestamp
        Field componentsField = AbstractComponentTracker.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Long> components = (Map<Object, Long>) componentsField.get(tracker);

        // Manipulate timestamps so that one entry is older than the stale threshold
        long now = System.currentTimeMillis();
        long fiveMinutes = 5L * CoreConstants.ONE_MINUTE;
        long staleTimestamp = now - fiveMinutes - 1_000L; // definitely stale
        long freshTimestamp = now; // not stale

        components.put(staleComponent, staleTimestamp);
        components.put(freshComponent, freshTimestamp);

        // Act – invoke the method under test with the current time
        tracker.removeStaleComponents(now);

        // Assert – the stale component must have been removed, the fresh one kept
        assertFalse("Stale component should have been removed", components.containsKey(staleComponent));
        assertTrue("Fresh component should remain", components.containsKey(freshComponent));
        assertEquals("Only one component should remain", 1, tracker.getComponentCount());
    }
}
