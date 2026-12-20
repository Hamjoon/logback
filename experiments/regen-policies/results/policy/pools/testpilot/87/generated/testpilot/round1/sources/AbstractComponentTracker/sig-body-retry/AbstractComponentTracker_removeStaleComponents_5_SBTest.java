package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests the {@link AbstractComponentTracker#removeStaleComponents(long)} method.
 * The test creates a concrete subclass of {@link AbstractComponentTracker},
 * inserts a component, manipulates its last‑access timestamp so that it is
 * considered stale, forces the removal interval to zero and then invokes
 * {@code removeStaleComponents}.  The expectation is that the component is
 * removed from the main tracking map.
 */
public class AbstractComponentTracker_removeStaleComponents_5_SBTest {

    /**
     * Concrete implementation of {@link AbstractComponentTracker} that
     * 1) always treats a component as stale (so removal depends only on the
     *    timestamp) and
     * 2) exposes the protected {@code componentMap} for verification.
     */
    private static class TestComponentTracker extends AbstractComponentTracker<Object> {

        TestComponentTracker() {
            super();
        }

        /** All components are considered stale for the purpose of this test. */
        @Override
        protected boolean isComponentStale(Object component) {
            return true;
        }

        /** Returns the internal map that holds the live components. */
        @SuppressWarnings("unchecked")
        Map<String, ?> getComponentMap() {
            // componentMap is declared in the superclass as
            // Map<String, ComponentAndTimestamp<T>>
            return (Map<String, ?>) this.componentMap;
        }
    }

    @Test
    public void testRemoveStaleComponents() throws Exception {
        // --------------------------------------------------------------------
        // 1. Set‑up a tracker and add a component.
        // --------------------------------------------------------------------
        TestComponentTracker tracker = new TestComponentTracker();
        String compName = "myComp";
        Object comp = new Object();
        tracker.addComponent(compName, comp);

        // --------------------------------------------------------------------
        // 2. Force the component to look stale.
        //    - Set the removal delay to 0 so that the tracker does not
        //      skip the removal iteration.
        //    - Manipulate the internal timestamp of the stored entry to a
        //      value far in the past.
        // --------------------------------------------------------------------
        // 2a. removalDelay is a protected long field in AbstractComponentTracker.
        Field removalDelayField = AbstractComponentTracker.class.getDeclaredField("removalDelay");
        removalDelayField.setAccessible(true);
        removalDelayField.setLong(tracker, 0L); // no delay → always eligible

        // 2b. The map entry is an instance of the private inner class
        //     ComponentAndTimestamp.  We set its 'lastAccessed' field.
        Field componentMapField = AbstractComponentTracker.class.getDeclaredField("componentMap");
        componentMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> componentMap = (Map<String, Object>) componentMapField.get(tracker);
        Object entry = componentMap.get(compName);
        assertNotNull("Component entry must exist after addComponent()", entry);

        // The inner class has a field named 'lastAccessed' (type long).
        Field lastAccessedField = entry.getClass().getDeclaredField("lastAccessed");
        lastAccessedField.setAccessible(true);
        long staleTime = System.currentTimeMillis()
                - (AbstractComponentTracker.DEFAULT_COMPONENT_REMOVAL_DELAY + 1000);
        lastAccessedField.setLong(entry, staleTime);

        // --------------------------------------------------------------------
        // 3. Invoke the method under test.
        // --------------------------------------------------------------------
        long now = System.currentTimeMillis();
        tracker.removeStaleComponents(now);

        // --------------------------------------------------------------------
        // 4. Verify that the stale component has been removed from the main map.
        // --------------------------------------------------------------------
        assertFalse("Stale component should have been removed from the main map",
                tracker.getComponentMap().containsKey(compName));
    }
}
