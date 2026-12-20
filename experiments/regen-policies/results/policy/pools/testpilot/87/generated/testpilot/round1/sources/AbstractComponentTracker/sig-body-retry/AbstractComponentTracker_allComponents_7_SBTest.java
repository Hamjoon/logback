package ch.qos.logback.core.spi;

import ch.qos.logback.core.spi.AbstractComponentTracker;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Map;

/**
 * Tests the {@link AbstractComponentTracker#allComponents()} method.
 */
public class AbstractComponentTracker_allComponents_7_SBTest {

    /**
     * Concrete implementation of {@link AbstractComponentTracker} that
     * provides a trivial {@code isComponentStale} implementation.
     */
    private static class TestTracker extends AbstractComponentTracker<String> {
        @Override
        protected boolean isComponentStale(String component) {
            // For the purpose of this test we never consider a component stale.
            return false;
        }
    }

    @Test
    public void testAllComponents() throws Exception {
        // --------------------------------------------------------------------
        // Create the concrete tracker.
        // --------------------------------------------------------------------
        TestTracker tracker = new TestTracker();

        // --------------------------------------------------------------------
        // Use reflection to obtain the two internal maps (liveMap and lingerersMap)
        // --------------------------------------------------------------------
        Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        liveMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> liveMap = (Map<String, Object>) liveMapField.get(tracker);

        Field lingerersMapField = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
        lingerersMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> lingerersMap = (Map<String, Object>) lingerersMapField.get(tracker);

        // --------------------------------------------------------------------
        // Obtain the private static Entry class via reflection.
        // --------------------------------------------------------------------
        Class<?> entryClass = Class.forName(
                "ch.qos.logback.core.spi.AbstractComponentTracker$Entry");
        entryClass.setAccessible(true);

        // --------------------------------------------------------------------
        // Create a live entry and put it into the live map.
        // --------------------------------------------------------------------
        Object liveEntry = entryClass
                .getDeclaredConstructor(Object.class, long.class)
                .newInstance("liveComponent", System.currentTimeMillis());
        liveMap.put("liveKey", liveEntry);

        // --------------------------------------------------------------------
        // Create a lingerer entry and put it into the lingerers map.
        // --------------------------------------------------------------------
        Object lingerEntry = entryClass
                .getDeclaredConstructor(Object.class, long.class)
                .newInstance("lingerComponent", System.currentTimeMillis());
        lingerersMap.put("lingerKey", lingerEntry);

        // --------------------------------------------------------------------
        // Invoke the method under test.
        // --------------------------------------------------------------------
        Collection<String> all = tracker.allComponents();

        // --------------------------------------------------------------------
        // Verify that both components are present, regardless of order.
        // --------------------------------------------------------------------
        assertEquals("Expected exactly two components", 2, all.size());
        assertThat(all, Matchers.containsInAnyOrder("liveComponent", "lingerComponent"));
    }
}
