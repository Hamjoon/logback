package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class AbstractComponentTracker_removeStaleComponents_5_STest {

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * that does nothing when a component is removed.
     */
    private static class TestTracker extends AbstractComponentTracker<Object> {
        @Override
        protected void componentRemoved(Object component) {
            // No‑op for the test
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
        long staleTimestamp = now - CoreConstants.FIVE_MINUTES - 1_000L; // definitely stale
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
