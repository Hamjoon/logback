package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link AbstractComponentTracker#removeStaleComponents(long)}.
 * The test creates a concrete tracker, injects stale timestamps via reflection
 * and verifies that stale components are removed only when the removal
 * iteration interval has elapsed.
 */
public class AbstractComponentTracker_removeStaleComponents_5_SBDTest {

    // -------------------------------------------------------------------------
    // Helper types
    // -------------------------------------------------------------------------

    /** Simple component used for tracking. */
    private static class MyComponent {
        final String name;
        MyComponent(String name) { this.name = name; }
        @Override public String toString() { return name; }
    }

    /** Concrete tracker exposing the protected configuration fields. */
    private static class TestTracker extends AbstractComponentTracker<MyComponent> {

        TestTracker() {
            // default ctor – configuration will be overridden via reflection in the test
        }

        @Override
        protected String getComponentName(MyComponent component) {
            return component.name;
        }

        @Override
        protected String getComponentKey(MyComponent component) {
            // key is the same as name for this simple test
            return component.name;
        }

        @Override
        protected boolean isComponentStale(MyComponent component) {
            // For the purpose of this test we rely on the age‑based logic only.
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // Reflection utilities
    // -------------------------------------------------------------------------

    /** Set a private/protected field on the given object (searches super‑classes). */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = findField(target.getClass(), fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /** Get a private/protected field from the given object (searches super‑classes). */
    @SuppressWarnings("unchecked")
    private static <T> T getField(Object target, String fieldName) throws Exception {
        Field f = findField(target.getClass(), fieldName);
        f.setAccessible(true);
        return (T) f.get(target);
    }

    /** Walk up the class hierarchy to locate a field. */
    private static Field findField(Class<?> clazz, String name) throws NoSuchFieldException {
        Class<?> cur = clazz;
        while (cur != null) {
            try {
                return cur.getDeclaredField(name);
            } catch (NoSuchFieldException e) {
                cur = cur.getSuperclass();
            }
        }
        throw new NoSuchFieldException(name);
    }

    // -------------------------------------------------------------------------
    // The test
    // -------------------------------------------------------------------------

    @Test
    public void testRemoveStaleComponents() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create tracker and configure thresholds
        // -----------------------------------------------------------------
        TestTracker tracker = new TestTracker();

        // stale age = 1 second, removal iteration interval = 0 (always allowed)
        setField(tracker, "staleComponentAge", 1000L);
        setField(tracker, "removalIterationInterval", 0L);
        // initialise the timestamp that guards repeated removals
        setField(tracker, "lastRemovalIterationTimestamp", 0L);

        // -----------------------------------------------------------------
        // 2. Add two components: one fresh, one stale
        // -----------------------------------------------------------------
        MyComponent fresh = new MyComponent("fresh");
        MyComponent stale = new MyComponent("stale");
        tracker.add(fresh);
        tracker.add(stale);

        // Force the stale component's lastAccessed to be older than the threshold
        long now = System.currentTimeMillis();

        // componentMap holds ComponentInfo objects; we treat the values as Object
        @SuppressWarnings("unchecked")
        Map<String, Object> componentMap = getField(tracker, "componentMap");

        Object staleInfo = componentMap.get("stale");
        Object freshInfo = componentMap.get("fresh");

        // ComponentInfo has a field called "lastAccessed"
        setField(staleInfo, "lastAccessed", now - 2000L); // 2 s ago → stale
        setField(freshInfo, "lastAccessed", now);        // recent

        // -----------------------------------------------------------------
        // 3. Invoke removal – stale component must disappear, fresh stays
        // -----------------------------------------------------------------
        tracker.removeStaleComponents(now);
        assertNull("Stale component should have been removed", tracker.get("stale"));
        assertNotNull("Fresh component must remain", tracker.get("fresh"));

        // -----------------------------------------------------------------
        // 4. Verify early‑return behaviour (too soon for another iteration)
        // -----------------------------------------------------------------
        // configure a non‑zero removal interval
        setField(tracker, "removalIterationInterval", 5000L); // 5 s

        // add a new stale component
        MyComponent stale2 = new MyComponent("stale2");
        tracker.add(stale2);

        // make it stale (age > staleComponentAge)
        Object stale2Info = componentMap.get("stale2");
        setField(stale2Info, "lastAccessed", now - 3000L); // 3 s ago

        // Call removal too early (now + 1 s < interval) – component must stay
        long tooSoon = now + 1000L;
        tracker.removeStaleComponents(tooSoon);
        assertNotNull("Component should NOT be removed when call is too soon",
                tracker.get("stale2"));

        // -----------------------------------------------------------------
        // 5. Call removal after the interval – stale component must be removed
        // -----------------------------------------------------------------
        long later = now + 6000L; // > 5 s after previous iteration
        tracker.removeStaleComponents(later);
        assertNull("Component must be removed after interval elapsed",
                tracker.get("stale2"));
    }
}
