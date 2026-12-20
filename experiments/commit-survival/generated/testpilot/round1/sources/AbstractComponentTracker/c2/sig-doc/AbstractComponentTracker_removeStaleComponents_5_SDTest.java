package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

/**
 * Tests the {@link AbstractComponentTracker#removeStaleComponents(long)} method.
 */
public class AbstractComponentTracker_removeStaleComponents_5_SDTest {

    @Test
    public void testRemoveStaleComponents() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a concrete tracker and two components (one recent,
        // one stale).  The concrete implementation records every call to
        // {@code detachComponent}.
        // -----------------------------------------------------------------
        TestTracker tracker = new TestTracker();

        Object recentComponent = new Object();
        Object staleComponent  = new Object();

        // add both components – this populates the internal map with the
        // current timestamp.
        tracker.addComponent(recentComponent);
        tracker.addComponent(staleComponent);

        // -----------------------------------------------------------------
        // Manipulate the timestamps so that one component is older than the
        // configured stale age.
        // -----------------------------------------------------------------
        Field mapField = AbstractComponentTracker.class.getDeclaredField("componentMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Object, Long> componentMap = (Map<Object, Long>) mapField.get(tracker);

        long now = System.currentTimeMillis();
        long staleAge = CoreConstants.DEFAULT_STALE_COMPONENT_AGE;

        // recent component: timestamp = now (not stale)
        componentMap.put(recentComponent, now);
        // stale component: timestamp = now - staleAge - 1 (definitely stale)
        componentMap.put(staleComponent, now - staleAge - 1L);

        // -----------------------------------------------------------------
        // Act – invoke the method under test.
        // -----------------------------------------------------------------
        tracker.removeStaleComponents(now);

        // -----------------------------------------------------------------
        // Assert – only the recent component should remain in the map and the
        // stale component must have been detached.
        // -----------------------------------------------------------------
        assertEquals("Only the recent component should remain", 1, componentMap.size());
        assertTrue("Map must contain the recent component", componentMap.containsKey(recentComponent));
        assertFalse("Map must not contain the stale component", componentMap.containsKey(staleComponent));

        // verify that detachComponent was called exactly once with the stale component
        assertThat("Detached components list should contain only the stale component",
                tracker.detachedComponents, Matchers.contains(staleComponent));
    }

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * that records every call to {@code detachComponent}.
     */
    private static class TestTracker extends AbstractComponentTracker<Object> {
        final List<Object> detachedComponents = new ArrayList<>();

        @Override
        protected void detachComponent(Object component) {
            detachedComponents.add(component);
        }
    }
}
