package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.lang.reflect.Field;

/**
 * Tests the {@link AbstractComponentTracker#removeStaleComponents(long)} method.
 */
public class AbstractComponentTracker_removeStaleComponents_5_SDTest {

    /**
     * Concrete subclass that exposes the protected API of {@link AbstractComponentTracker}
     * and implements the required abstract method.
     */
    private static class TestTracker extends AbstractComponentTracker {

        /** {@inheritDoc} */
        @Override
        protected boolean isComponentStale(Object component) {
            // For the purpose of this test we rely solely on the timestamp based
            // staleness logic provided by {@link AbstractComponentTracker}.
            // Returning {@code false} disables any additional custom staleness checks.
            return false;
        }

        /** Expose the protected setter. */
        public void setComponentStalenessThreshold(long threshold) {
            super.setComponentStalenessThreshold(threshold);
        }

        /** Expose the protected adder. */
        public void addComponent(String name, Object component) {
            super.addComponent(name, component);
        }

        /** Expose the protected getter. */
        public Object getComponent(String name) {
            return super.getComponent(name);
        }

        /** Expose the protected stale‑removal method. */
        public void removeStaleComponents(long now) {
            super.removeStaleComponents(now);
        }

        /** Returns the number of components currently tracked (for assertions). */
        int componentCount() throws Exception {
            Field f = AbstractComponentTracker.class.getDeclaredField("components");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, ?> map = (Map<String, ?>) f.get(this);
            return map.size();
        }
    }

    @Test
    public void testRemoveStaleComponents() throws Exception {
        // Create a tracker and configure a very short staleness threshold (1 s)
        TestTracker tracker = new TestTracker();
        tracker.setComponentStalenessThreshold(1000L); // 1 second

        // Two dummy components
        Object freshComponent = new Object();
        Object staleComponent = new Object();

        // Register both components
        tracker.addComponent("fresh", freshComponent);
        tracker.addComponent("stale", staleComponent);

        // Touch the fresh component so its lastAccessed is now
        assertSame(freshComponent, tracker.getComponent("fresh"));

        // -----------------------------------------------------------------
        // Manipulate the internal timestamp of the stale component so that it
        // appears to have been accessed 2 seconds ago (i.e. older than the
        // 1‑second threshold).
        // -----------------------------------------------------------------
        // Obtain the private 'components' map
        Field componentsField = AbstractComponentTracker.class.getDeclaredField("components");
        componentsField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> componentsMap = (Map<String, Object>) componentsField.get(tracker);

        // The map values are instances of the private static inner class
        // AbstractComponentTracker.ComponentInfo.  We need to set its
        // 'lastAccessed' field.
        Class<?> ciClass = Class.forName(
                "ch.qos.logback.core.spi.AbstractComponentTracker$ComponentInfo");
        Field lastAccessedField = ciClass.getDeclaredField("lastAccessed");
        lastAccessedField.setAccessible(true);

        Object staleInfo = componentsMap.get("stale");
        long staleTimestamp = System.currentTimeMillis() - 2000L; // 2 s in the past
        lastAccessedField.setLong(staleInfo, staleTimestamp);

        // -----------------------------------------------------------------
        // Invoke the method under test
        // -----------------------------------------------------------------
        long now = System.currentTimeMillis();
        tracker.removeStaleComponents(now);

        // -----------------------------------------------------------------
        // Verify that the stale component has been removed while the fresh
        // component remains.
        // -----------------------------------------------------------------
        assertNull("Stale component should have been removed", tracker.getComponent("stale"));
        assertSame("Fresh component must still be present", freshComponent,
                tracker.getComponent("fresh"));
        assertEquals("Only the fresh component should remain", 1, tracker.componentCount());
    }
}
