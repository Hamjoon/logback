package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link AbstractComponentTracker#removeStaleComponents(long)}.
 * The test exercises both the normal stale‑removal path and the
 * early‑exit optimisation performed by {@code isTooSoonForRemovalIteration}.
 */
public class AbstractComponentTracker_removeStaleComponents_5_SBDTest {

    @Test
    public void testRemoveStaleComponents() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a concrete tracker (the class is abstract, we use an
        //    anonymous subclass).  The generic type is Object – any object
        //    will do for the purpose of the test.
        // -----------------------------------------------------------------
        AbstractComponentTracker<Object> tracker = new AbstractComponentTracker<Object>() {
            // The abstract method must be implemented; for the purpose of this
            // test we consider every component stale once the time‑based check
            // has passed.
            @Override
            protected boolean isComponentStale(Object component) {
                return true;
            }
        };

        // -----------------------------------------------------------------
        // 2. Make the removal delay deterministic and short (1 second) so
        //    we can control “stale” vs “fresh” components without waiting.
        // -----------------------------------------------------------------
        setPrivateField(tracker, "removalDelay", 1000L); // 1 s

        // -----------------------------------------------------------------
        // 3. Add a component that will become *stale*.
        // -----------------------------------------------------------------
        String staleKey = "staleComp";
        Object staleComp = new Object();
        invokeAddComponent(tracker, staleKey, staleComp);

        // Force its last‑access timestamp to be older than the removalDelay.
        long now = System.currentTimeMillis();
        setComponentLastAccess(tracker, staleKey, now - 2000L); // 2 s ago → stale

        // -----------------------------------------------------------------
        // 4. Add a component that will stay *fresh*.
        // -----------------------------------------------------------------
        String freshKey = "freshComp";
        Object freshComp = new Object();
        invokeAddComponent(tracker, freshKey, freshComp);
        setComponentLastAccess(tracker, freshKey, now); // just accessed

        // -----------------------------------------------------------------
        // 5. Invoke the method under test – it should purge only the stale
        //    component.
        // -----------------------------------------------------------------
        tracker.removeStaleComponents(now);

        Map<String, Object> componentMap = getPrivateField(tracker, "componentMap");
        assertTrue("Stale component should have been removed", !componentMap.containsKey(staleKey));
        assertTrue("Fresh component must remain", componentMap.containsKey(freshKey));

        // -----------------------------------------------------------------
        // 6. Verify the early‑exit optimisation: set the last removal
        //    iteration to “now” and call the method with a timestamp that
        //    is *not* far enough ahead (less than removalDelay).  No further
        //    removal must happen.
        // -----------------------------------------------------------------
        setPrivateField(tracker, "lastRemovalIteration", now);
        // Advance time only 500 ms – less than the 1 s removalDelay.
        long tooSoon = now + 500L;
        tracker.removeStaleComponents(tooSoon);

        // The fresh component must still be present.
        componentMap = getPrivateField(tracker, "componentMap");
        assertTrue("Component should still be present after early‑exit", componentMap.containsKey(freshKey));
    }

    // -----------------------------------------------------------------
    // Helper utilities – reflection based to avoid depending on internal
    // implementation details of AbstractComponentTracker.
    // -----------------------------------------------------------------
    @SuppressWarnings("unchecked")
    private static Map<String, Object> getPrivateField(Object target, String name) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(name);
        f.setAccessible(true);
        return (Map<String, Object>) f.get(target);
    }

    private static void setPrivateField(Object target, String name, long value) throws Exception {
        Field f = target.getClass().getSuperclass().getDeclaredField(name);
        f.setAccessible(true);
        f.setLong(target, value);
    }

    private static void setComponentLastAccess(Object tracker, String key, long timestamp) throws Exception {
        // componentLastAccessMap holds the last‑access time for each component.
        Field f = tracker.getClass().getSuperclass().getDeclaredField("componentLastAccessMap");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Long> lastAccessMap = (Map<String, Long>) f.get(tracker);
        lastAccessMap.put(key, timestamp);
    }

    private static void invokeAddComponent(AbstractComponentTracker<Object> tracker,
                                            String name,
                                            Object component) throws Exception {
        // The method is protected; we make it accessible via reflection.
        java.lang.reflect.Method m = tracker.getClass().getSuperclass()
                .getDeclaredMethod("addComponent", String.class, Object.class);
        m.setAccessible(true);
        m.invoke(tracker, name, component);
    }
}
