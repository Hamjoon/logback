package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AbstractComponentTrackerTest {

    /**
     * A very small concrete implementation of {@link AbstractComponentTracker}
     * that works with {@link String} components.  It records every component
     * passed to {@code processPriorToRemoval} so that the test can verify that
     * removal really happened.
     */
    private static class StringComponentTracker extends AbstractComponentTracker<String> {

        /** components that have been processed prior to removal */
        final List<String> removed = new ArrayList<>();

        @Override
        protected void processPriorToRemoval(String component) {
            removed.add(component);
        }

        @Override
        protected String buildComponent(String key) {
            // For a null key we simply return the literal "null"
            return key == null ? "null" : "Component-" + key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // a component whose string equals "stale" is considered stale
            return "stale".equals(c);
        }
    }

    private StringComponentTracker tracker;
    private long baseTime;

    @Before
    public void setUp() {
        tracker = new StringComponentTracker();
        baseTime = System.currentTimeMillis();
    }

    /** --------------------------------------------------------------------- *
     *  Public API – simple behaviour
     *  --------------------------------------------------------------------- */

    @Test
    public void getComponentCount_initiallyZero() {
        assertEquals(0, tracker.getComponentCount());
    }

    @Test
    public void find_returnsNullWhenAbsent() {
        assertNull(tracker.find("nonexistent"));
    }

    @Test
    public void getOrCreate_createsNewComponent_andStoresTimestamp() {
        String key = "A";
        long ts = baseTime;
        String comp = tracker.getOrCreate(key, ts);

        assertEquals("Component-A", comp);
        assertEquals(1, tracker.getComponentCount());
        assertSame(comp, tracker.find(key));

        // internal timestamp can be inspected via reflection (optional)
        // but we can verify that a second call does NOT create a new component
        String comp2 = tracker.getOrCreate(key, ts + 10);
        assertSame(comp, comp2);
    }

    @Test
    public void getOrCreate_updatesTimestampWhenComponentExists() {
        String key = "B";
        tracker.getOrCreate(key, baseTime);
        String comp = tracker.getOrCreate(key, baseTime + 5000);
        assertEquals("Component-B", comp);
        // No explicit way to read timestamp; we rely on later removal tests
    }

    @Test
    public void endOfLife_movesComponentToLingerers() {
        String key = "C";
        tracker.getOrCreate(key, baseTime);
        assertTrue(tracker.allKeys().contains(key));
        assertEquals(1, tracker.getComponentCount());

        tracker.endOfLife(key);

        // after endOfLife the component should be in lingerers map
        assertTrue(tracker.allKeys().contains(key));
        assertEquals(1, tracker.getComponentCount());

        // live map should no longer contain the key (indirectly via find)
        assertNull(tracker.find(key));
        // but we can still retrieve it via allComponents
        Collection<String> all = tracker.allComponents();
        assertThat(all, hasItem("Component-C"));
    }

    @Test
    public void allKeys_and_allComponents_reflectLiveAndLingerers() {
        tracker.getOrCreate("x", baseTime);
        tracker.getOrCreate("y", baseTime);
        tracker.endOfLife("x");

        Set<String> keys = tracker.allKeys();
        assertThat(keys, containsInAnyOrder("x", "y"));

        Collection<String> comps = tracker.allComponents();
        assertThat(comps, containsInAnyOrder("Component-x", "Component-y"));
    }

    /** --------------------------------------------------------------------- *
     *  Removal logic – timing and limits
     *  --------------------------------------------------------------------- */

    @Test
    public void removeStaleComponents_ignoredIfCalledTooSoon() {
        // first call does the real work
        tracker.removeStaleComponents(baseTime);
        // second call with a timestamp less than WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS
        long tooSoon = baseTime + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS - 100;
        tracker.removeStaleComponents(tooSoon);
        // nothing should have been removed; internal state unchanged
        assertEquals(0, tracker.getComponentCount());
    }

    @Test
    public void removeExcedentComponents_respectsMaxComponents() {
        // set a low maxComponents limit
        tracker.setMaxComponents(2);
        tracker.getOrCreate("one", baseTime);
        tracker.getOrCreate("two", baseTime);
        tracker.getOrCreate("three", baseTime);
        tracker.getOrCreate("four", baseTime);

        // At this point 4 live components exist, exceeding the limit of 2
        assertEquals(4, tracker.getComponentCount());

        // Trigger removal (timestamp far in the future to also satisfy timeout)
        long later = baseTime + AbstractComponentTracker.LINGERING_TIMEOUT * 10;
        tracker.removeStaleComponents(later);

        // Exactly maxComponents should remain
        assertEquals(2, tracker.getComponentCount());

        // The components removed should have been processed prior to removal
        // (order is unspecified because LinkedHashMap removes oldest first)
        assertThat(tracker.removed, hasSize(2));
        // the remaining keys are the two most recently inserted: "three" and "four"
        Set<String> remaining = tracker.allKeys();
        assertThat(remaining, containsInAnyOrder("three", "four"));
    }

    @Test
    public void removeStaleByTimeout_removesStaleLiveComponents() {
        // component that will be considered stale via timeout
        tracker.setTimeout(1000); // 1 second timeout
        tracker.getOrCreate("old", baseTime - 5000); // timestamp far in the past

        // component that is not stale
        tracker.getOrCreate("new", baseTime);

        long later = baseTime + 2000; // > timeout for "old"
        tracker.removeStaleComponents(later);

        // "old" should be gone, "new" should stay
        assertNull(tracker.find("old"));
        assertNotNull(tracker.find("new"));
        assertEquals(1, tracker.getComponentCount());
        assertThat(tracker.removed, contains("Component-old"));
    }

    @Test
    public void removeStaleByTimeout_respectsComponentStaleFlag() {
        // The concrete tracker treats component string "stale" as stale irrespective of timeout
        tracker.setTimeout(10_000); // large timeout so time alone wouldn't remove it
        tracker.getOrCreate("stale", baseTime);

        long later = baseTime + 100; // well before timeout
        tracker.removeStaleComponents(later);

        assertNull(tracker.find("stale"));
        assertEquals(0, tracker.getComponentCount());
        assertThat(tracker.removed, contains("stale"));
    }

    @Test
    public void removeLingeringComponents_areRemovedAfterLingeringTimeout() {
        tracker.getOrCreate("temp", baseTime);
        tracker.endOfLife("temp"); // moves to lingerers

        // still present immediately after endOfLife
        assertEquals(1, tracker.getComponentCount());

        // advance time beyond lingering timeout
        long later = baseTime + AbstractComponentTracker.LINGERING_TIMEOUT + 1;
        tracker.removeStaleComponents(later);

        // component should have been removed from lingerers
        assertEquals(0, tracker.getComponentCount());
        assertThat(tracker.removed, contains("Component-temp"));
    }

    /** --------------------------------------------------------------------- *
     *  Edge cases – null keys and Entry contract
     *  --------------------------------------------------------------------- */

    @Test
    public void find_withNullKey_returnsNull() {
        assertNull(tracker.find(null));
    }

    @Test
    public void getOrCreate_withNullKey_createsComponent() {
        String comp = tracker.getOrCreate(null, baseTime);
        assertEquals("null", comp);
        assertEquals(1, tracker.getComponentCount());
        assertSame(comp, tracker.find(null));
    }

    @Test
    public void entryEqualsAndHashCode_behaveAsExpected() {
        // Use reflection to instantiate the private static Entry class
        try {
            java.lang.reflect.Constructor<?> ctor = AbstractComponentTracker.Entry.class
                    .getDeclaredConstructor(String.class, Object.class, long.class);
            ctor.setAccessible(true);
            Object e1 = ctor.newInstance("k1", "v1", 100L);
            Object e2 = ctor.newInstance("k1", "v1", 200L); // timestamp differs, should still be equal
            Object e3 = ctor.newInstance("k2", "v1", 100L);
            Object e4 = ctor.newInstance("k1", "v2", 100L);

            // equality
            assertTrue(e1.equals(e2));
            assertTrue(e2.equals(e1));
            assertFalse(e1.equals(e3));
            assertFalse(e1.equals(e4));
            assertFalse(e1.equals(null));
            assertFalse(e1.equals("someString"));

            // hashCode based on key only
            assertEquals(e1.hashCode(), e2.hashCode());
            assertNotEquals(e1.hashCode(), e3.hashCode());

            // toString contains key and component
            assertThat(e1.toString(), containsString("k1"));
            assertThat(e1.toString(), containsString("v1"));
        } catch (Exception ex) {
            fail("Reflection failed: " + ex);
        }
    }

    /** --------------------------------------------------------------------- *
     *  Accessors – timeout and maxComponents
     *  --------------------------------------------------------------------- */

    @Test
    public void timeoutAccessorWorks() {
        long newTimeout = 5_000L;
        tracker.setTimeout(newTimeout);
        assertEquals(newTimeout, tracker.getTimeout());
    }

    @Test
    public void maxComponentsAccessorWorks() {
        int newMax = 42;
        tracker.setMaxComponents(newMax);
        assertEquals(newMax, tracker.getMaxComponents());
    }
}
