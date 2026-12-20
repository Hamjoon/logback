package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Constructor;

/**
 * Tests for {@link AbstractComponentTracker#endOfLife(String)}.
 */
public class AbstractComponentTracker_endOfLife_4_SBDTest {

    @Test
    public void testEndOfLife() throws Exception {
        // -----------------------------------------------------------------
        // Create a concrete tracker (the abstract class requires a name for
        // the component – we simply use the component's {@code toString()}.
        // It also requires an implementation of {@code isComponentStale}.
        // -----------------------------------------------------------------
        AbstractComponentTracker<Object> tracker = new AbstractComponentTracker<Object>() {
            @Override
            protected String getComponentName(Object component) {
                return component.toString();
            }

            @Override
            protected boolean isComponentStale(Object component) {
                // For the purpose of this test we never consider a component stale.
                return false;
            }
        };

        // -----------------------------------------------------------------
        // Prepare a component and put it directly into the live map.
        // The {@code Entry} class is private, therefore we create an instance
        // via reflection.
        // -----------------------------------------------------------------
        String key = "testKey";
        Object component = new Object();

        // Obtain the private static inner class AbstractComponentTracker.Entry
        Class<?> entryClass = Class.forName(
                "ch.qos.logback.core.spi.AbstractComponentTracker$Entry");
        Constructor<?> ctor = entryClass.getDeclaredConstructor(Object.class);
        ctor.setAccessible(true);
        Object entryInstance = ctor.newInstance(component);

        // The liveMap field is protected, so we can access it directly.
        tracker.liveMap.put(key, entryInstance);

        // Verify the initial state.
        assertTrue("Component must be in liveMap before endOfLife",
                tracker.liveMap.containsKey(key));
        assertFalse("Component must not be in lingerersMap before endOfLife",
                tracker.lingerersMap.containsKey(key));

        // -----------------------------------------------------------------
        // Invoke the method under test.
        // -----------------------------------------------------------------
        tracker.endOfLife(key);

        // -----------------------------------------------------------------
        // After endOfLife the entry should have been moved from liveMap to
        // lingerersMap, preserving the original component instance.
        // -----------------------------------------------------------------
        assertFalse("liveMap must no longer contain the key after endOfLife",
                tracker.liveMap.containsKey(key));
        assertTrue("lingerersMap must contain the key after endOfLife",
                tracker.lingerersMap.containsKey(key));

        // Retrieve the entry from lingerersMap via reflection to inspect its
        // component field (also private).
        Object lingerEntry = tracker.lingerersMap.get(key);
        java.lang.reflect.Field componentField = entryClass.getDeclaredField("component");
        componentField.setAccessible(true);
        Object lingerComponent = componentField.get(lingerEntry);

        assertThat("The lingerer entry must hold the original component instance",
                lingerComponent, Matchers.sameInstance(component));

        // -----------------------------------------------------------------
        // Calling endOfLife with a non‑existent key must be a no‑op and must
        // not affect existing entries.
        // -----------------------------------------------------------------
        tracker.endOfLife("nonexistent");
        assertFalse("non‑existent key must not appear in liveMap",
                tracker.liveMap.containsKey("nonexistent"));
        assertFalse("non‑existent key must not appear in lingerersMap",
                tracker.lingerersMap.containsKey("nonexistent"));
        // Existing lingerer must still be present.
        assertTrue("Existing lingerer must still be present after a no‑op call",
                tracker.lingerersMap.containsKey(key));
    }
}
