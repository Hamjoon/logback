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
     * Concrete implementation of {@link AbstractComponentTracker} that exposes the
     * protected maps via reflection so that we can inject test data.
     */
    private static class TestTracker extends AbstractComponentTracker<String> {
        // No additional behaviour – we only need a concrete class.
    }

    @Test
    public void testAllComponents() throws Exception {
        // Create the concrete tracker.
        TestTracker tracker = new TestTracker();

        // --------------------------------------------------------------------
        // Use reflection to obtain the two internal maps (liveMap and lingerersMap)
        // --------------------------------------------------------------------
        Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        liveMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AbstractComponentTracker.Entry<String>> liveMap =
                (Map<String, AbstractComponentTracker.Entry<String>>) liveMapField.get(tracker);

        Field lingerersMapField = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
        lingerersMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, AbstractComponentTracker.Entry<String>> lingerersMap =
                (Map<String, AbstractComponentTracker.Entry<String>>) lingerersMapField.get(tracker);

        // --------------------------------------------------------------------
        // Populate the maps with test entries.
        // --------------------------------------------------------------------
        // The Entry class is protected static inside AbstractComponentTracker,
        // we can instantiate it via reflection.
        Class<?> entryClass = AbstractComponentTracker.Entry.class;

        // live entry
        Object liveEntry = entryClass
                .getDeclaredConstructor(Object.class, long.class)
                .newInstance("liveComponent", System.currentTimeMillis());
        liveMap.put("liveKey", (AbstractComponentTracker.Entry<String>) liveEntry);

        // lingerer entry
        Object lingerEntry = entryClass
                .getDeclaredConstructor(Object.class, long.class)
                .newInstance("lingerComponent", System.currentTimeMillis());
        lingerersMap.put("lingerKey", (AbstractComponentTracker.Entry<String>) lingerEntry);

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
