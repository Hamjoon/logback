package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link AbstractComponentTracker#endOfLife(String)}.
 */
public class AbstractComponentTracker_endOfLife_4_SBDTest {

    @Test
    public void testEndOfLife() {
        // -----------------------------------------------------------------
        // Create a concrete tracker (the abstract class requires a name for
        // the component – we simply use the component's {@code toString()}).
        // -----------------------------------------------------------------
        AbstractComponentTracker<Object> tracker = new AbstractComponentTracker<Object>() {
            @Override
            protected String getComponentName(Object component) {
                return component.toString();
            }
        };

        // -----------------------------------------------------------------
        // Prepare a component and put it directly into the live map.
        // (The test resides in the same package, therefore it can access the
        // protected fields and the package‑private {@code Entry} class.)
        // -----------------------------------------------------------------
        String key = "testKey";
        Object component = new Object();
        tracker.liveMap.put(key, new AbstractComponentTracker.Entry<>(component));

        // Verify the initial state.
        assertTrue("Component must be in liveMap before endOfLife", tracker.liveMap.containsKey(key));
        assertFalse("Component must not be in lingerersMap before endOfLife", tracker.lingerersMap.containsKey(key));

        // -----------------------------------------------------------------
        // Invoke the method under test.
        // -----------------------------------------------------------------
        tracker.endOfLife(key);

        // -----------------------------------------------------------------
        // After endOfLife the entry should have been moved from liveMap to
        // lingerersMap, preserving the original component instance.
        // -----------------------------------------------------------------
        assertFalse("liveMap must no longer contain the key after endOfLife", tracker.liveMap.containsKey(key));
        assertTrue("lingerersMap must contain the key after endOfLife", tracker.lingerersMap.containsKey(key));

        AbstractComponentTracker.Entry<Object> lingerEntry = tracker.lingerersMap.get(key);
        assertThat("The lingerer entry must hold the original component instance",
                lingerEntry.component, Matchers.sameInstance(component));

        // -----------------------------------------------------------------
        // Calling endOfLife with a non‑existent key must be a no‑op and must
        // not affect existing entries.
        // -----------------------------------------------------------------
        tracker.endOfLife("nonexistent");
        assertFalse("non‑existent key must not appear in liveMap", tracker.liveMap.containsKey("nonexistent"));
        assertFalse("non‑existent key must not appear in lingerersMap", tracker.lingerersMap.containsKey("nonexistent"));
        // Existing lingerer must still be present.
        assertTrue("Existing lingerer must still be present after a no‑op call", tracker.lingerersMap.containsKey(key));
    }
}
