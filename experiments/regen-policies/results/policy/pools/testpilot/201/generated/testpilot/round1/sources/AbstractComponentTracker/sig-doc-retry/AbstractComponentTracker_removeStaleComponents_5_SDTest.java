package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link AbstractComponentTracker#removeStaleComponents(long)}.
 */
public class AbstractComponentTracker_removeStaleComponents_5_SDTest {

    /**
     * A minimal concrete implementation of {@link AbstractComponentTracker}
     * that tracks plain {@link Object} instances. The component name is simply
     * the {@code toString()} value of the component.
     */
    private static class TestTracker extends AbstractComponentTracker<Object> {

        @Override
        protected String getComponentName(Object component) {
            return component.toString();
        }

        /** The tracker does not consider any component intrinsically stale. */
        @Override
        protected boolean isComponentStale(Object component) {
            return false;
        }

        /** Helper to expose the internal map for test manipulation. */
        @SuppressWarnings("unchecked")
        Map<String, Object> internalMap() throws Exception {
            Field f = AbstractComponentTracker.class.getDeclaredField("components");
            f.setAccessible(true);
            return (Map<String, Object>) f.get(this);
        }

        /** Helper to set the timestamp of a stored component via reflection. */
        void setTimestamp(String name, long ts) throws Exception {
            Object cat = internalMap().get(name);
            assertNotNull("Component '" + name + "' not found in tracker", cat);
            Field tsField = cat.getClass().getDeclaredField("timestamp");
            tsField.setAccessible(true);
            tsField.setLong(cat, ts);
        }
    }

    @Test
    public void testRemoveStaleComponents() throws Exception {
        // Create tracker and configure a very short max age (1 second)
        TestTracker tracker = new TestTracker();
        tracker.setMaxComponentAge(1000L); // 1 second

        // Two distinct components
        Object compFresh = new Object() {
            @Override public String toString() { return "fresh"; }
        };
        Object compStale = new Object() {
            @Override public String toString() { return "stale"; }
        };

        // Add both components
        tracker.addComponent(compFresh);
        tracker.addComponent(compStale);

        // Simulate timestamps:
        //   - fresh component accessed just now
        //   - stale component last accessed 2 seconds ago
        long now = System.currentTimeMillis();
        tracker.setTimestamp("fresh", now);               // not stale
        tracker.setTimestamp("stale", now - 2_000L);      // stale (> max age)

        // Invoke the method under test
        tracker.removeStaleComponents(now);

        // Verify that the stale component has been removed
        assertNull("Stale component should have been removed",
                tracker.getComponent("stale"));

        // Verify that the fresh component is still present
        assertSame("Fresh component must remain",
                compFresh,
                tracker.getComponent("fresh"));
    }
}
