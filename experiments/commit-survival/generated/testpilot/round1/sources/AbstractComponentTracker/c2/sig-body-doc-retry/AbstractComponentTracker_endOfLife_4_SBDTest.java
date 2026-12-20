package ch.qos.logback.core.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.util.Map;

/**
 * Tests for {@link AbstractComponentTracker#endOfLife(String)}.
 */
public class AbstractComponentTracker_endOfLife_4_SBDTest {

    /**
     * Minimal concrete implementation of {@link AbstractComponentTracker}
     * that exposes the internal maps for verification and provides a stub
     * implementation of the abstract {@code isComponentStale} method.
     */
    private static class TestTracker extends AbstractComponentTracker<Object> {

        @Override
        protected boolean isComponentStale(Object component) {
            // For the purpose of this test the staleness check is irrelevant.
            return false;
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> live() {
            // The underlying map holds {@code Entry<T>} instances, but we treat them as raw objects.
            return (Map) liveMap;
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> lingerers() {
            // Same reasoning as {@link #live()}.
            return (Map) lingerersMap;
        }
    }

    /**
     * Helper that creates an instance of the private {@code Entry} class via reflection.
     */
    private static Object newEntry(Object component) {
        try {
            Class<?> entryClass = Class.forName(
                    "ch.qos.logback.core.spi.AbstractComponentTracker$Entry");
            Constructor<?> ctor = entryClass.getDeclaredConstructor(Object.class);
            ctor.setAccessible(true);
            return ctor.newInstance(component);
        } catch (Exception e) {
            throw new RuntimeException("Unable to instantiate Entry", e);
        }
    }

    @Test
    public void testEndOfLife() {
        TestTracker tracker = new TestTracker();

        // --- scenario 1: key is present in liveMap -------------------------
        String key = "presentKey";
        Object component = new Object();
        Object entry = newEntry(component);

        // put the entry into the live map manually (using raw types)
        tracker.live().put(key, entry);

        // pre‑conditions
        assertTrue("liveMap should contain the key before endOfLife",
                tracker.live().containsKey(key));
        assertFalse("lingerersMap should not contain the key before endOfLife",
                tracker.lingerers().containsKey(key));

        // invoke the method under test
        tracker.endOfLife(key);

        // post‑conditions
        assertFalse("liveMap should no longer contain the key after endOfLife",
                tracker.live().containsKey(key));
        assertTrue("lingerersMap should contain the key after endOfLife",
                tracker.lingerers().containsKey(key));
        assertSame("The same Entry instance must be moved to lingerersMap",
                entry, tracker.lingerers().get(key));

        // --- scenario 2: key is absent ------------------------------------
        int liveSizeBefore = tracker.live().size();
        int lingerSizeBefore = tracker.lingerers().size();

        tracker.endOfLife("absentKey");

        // maps must remain unchanged
        assertEquals("liveMap size must stay unchanged when key is absent",
                liveSizeBefore, tracker.live().size());
        assertEquals("lingerersMap size must stay unchanged when key is absent",
                lingerSizeBefore, tracker.lingerers().size());
    }
}
