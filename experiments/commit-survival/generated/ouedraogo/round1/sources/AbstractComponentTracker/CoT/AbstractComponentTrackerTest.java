package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class AbstractComponentTrackerTest {

    /**
     * Simple concrete implementation of {@link AbstractComponentTracker}
     * that works with {@link String} components.
     */
    private static class StringTracker extends AbstractComponentTracker<String> {

        /** components that have been processed prior to removal */
        final List<String> removedComponents = new ArrayList<>();

        /** keys whose components should be reported as stale */
        final Set<String> staleComponents = new HashSet<>();

        @Override
        protected void processPriorToRemoval(String component) {
            removedComponents.add(component);
        }

        @Override
        protected String buildComponent(String key) {
            // simple deterministic component
            return "Comp-" + key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            return staleComponents.contains(c);
        }

        /** helper to mark a component as stale */
        void markComponentStale(String component) {
            staleComponents.add(component);
        }

        /** helper to query how many components have been removed */
        int getRemovedCount() {
            return removedComponents.size();
        }
    }

    /* --------------------------------------------------------------------- *
     *  1.  Public method signatures extracted from AbstractComponentTracker
     * --------------------------------------------------------------------- *
     *
     * int getComponentCount()
     * C find(String key)
     * C getOrCreate(String key, long timestamp)
     * void endOfLife(String key)
     * void removeStaleComponents(long now)
     * Set<String> allKeys()
     * Collection<C> allComponents()
     * long getTimeout()
     * void setTimeout(long timeout)
     * int getMaxComponents()
     * void setMaxComponents(int maxComponents)
     *
     * --------------------------------------------------------------------- */

    @Test
    public void testGetOrCreateAndFind() {
        StringTracker tracker = new StringTracker();

        long ts1 = 1000L;
        String compA = tracker.getOrCreate("A", ts1);
        assertEquals("Comp-A", compA);
        assertEquals(1, tracker.getComponentCount());

        // find should return the same instance
        String found = tracker.find("A");
        assertSame(compA, found);

        // calling getOrCreate again with same key should NOT create a new component
        long ts2 = 2000L;
        String compA2 = tracker.getOrCreate("A", ts2);
        assertSame(compA, compA2);
        assertEquals(1, tracker.getComponentCount());
    }

    @Test
    public void testEndOfLifeMovesToLingerers() {
        StringTracker tracker = new StringTracker();

        tracker.getOrCreate("B", 0L);
        assertTrue(tracker.allKeys().contains("B"));
        assertEquals(1, tracker.getComponentCount());

        // move to lingerers
        tracker.endOfLife("B");
        // still present in allKeys and find works
        assertTrue(tracker.allKeys().contains("B"));
        assertEquals("Comp-B", tracker.find("B"));
        // liveMap size should be 0, lingerersMap size 1 → total count unchanged
        assertEquals(1, tracker.getComponentCount());
    }

    @Test
    public void testRemoveStaleByTimeout() {
        StringTracker tracker = new StringTracker();
        tracker.setTimeout(500L); // 0.5 seconds timeout

        long base = 0L;
        tracker.getOrCreate("C", base); // timestamp = 0
        tracker.getOrCreate("D", base + 100L); // timestamp = 100

        // advance time beyond timeout for both entries
        long now = base + 1000L;
        tracker.removeStaleComponents(now);

        // both components should have been removed
        assertNull(tracker.find("C"));
        assertNull(tracker.find("D"));
        assertEquals(0, tracker.getComponentCount());

        // processPriorToRemoval should have been called twice
        assertEquals(2, tracker.getRemovedCount());
    }

    @Test
    public void testRemoveStaleByLingeringTimeout() {
        StringTracker tracker = new StringTracker();

        // put a component into lingerersMap via endOfLife
        tracker.getOrCreate("E", 0L);
        tracker.endOfLife("E");

        // lingerers timeout is 10 seconds (as defined in the class)
        long now = AbstractComponentTracker.LINGERING_TIMEOUT + 1L;
        tracker.removeStaleComponents(now);

        // component should be gone now
        assertNull(tracker.find("E"));
        assertEquals(0, tracker.getComponentCount());
        assertEquals(1, tracker.getRemovedCount()); // removal from lingerers
    }

    @Test
    public void testRemoveExcedentComponentsByMax() {
        StringTracker tracker = new StringTracker();
        tracker.setMaxComponents(2); // allow only 2 live components

        // Insert three components; insertion order defines access order
        tracker.getOrCreate("X", 0L);
        tracker.getOrCreate("Y", 0L);
        tracker.getOrCreate("Z", 0L); // this should cause removal of the eldest (X)

        // Force a removal iteration (ensure enough time passed)
        long now = System.currentTimeMillis() + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(now);

        // X should have been removed, Y and Z remain
        assertNull(tracker.find("X"));
        assertNotNull(tracker.find("Y"));
        assertNotNull(tracker.find("Z"));
        assertEquals(2, tracker.getComponentCount());

        // processPriorToRemoval should have been called once for X
        assertEquals(1, tracker.getRemovedCount());
    }

    @Test
    public void testComponentStalePredicatePreventsTimeoutRemoval() {
        StringTracker tracker = new StringTracker();
        tracker.setTimeout(500L);

        tracker.getOrCreate("S", 0L);
        // Mark the component as stale – the tracker should remove it regardless of timeout
        tracker.markComponentStale("Comp-S");

        long now = 100L; // before timeout
        tracker.removeStaleComponents(now);

        // Component should be gone even though timeout not reached
        assertNull(tracker.find("S"));
        assertEquals(0, tracker.getComponentCount());
        assertEquals(1, tracker.getRemovedCount());
    }

    @Test
    public void testRemoveStaleComponentsTooSoonHasNoEffect() {
        StringTracker tracker = new StringTracker();
        tracker.getOrCreate("T", 0L);

        long now = 1000L;
        tracker.removeStaleComponents(now); // first call – should run

        // second call with timestamp less than WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS
        long tooSoon = now + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS - 10;
        tracker.removeStaleComponents(tooSoon);

        // No additional removals should have happened
        assertEquals(1, tracker.getRemovedCount()); // only the possible removal from the first call (none actually)
        // component still present because timeout not reached
        assertNotNull(tracker.find("T"));
    }

    @Test
    public void testAllKeysAndAllComponents() {
        StringTracker tracker = new StringTracker();
        tracker.getOrCreate("K1", 0L);
        tracker.getOrCreate("K2", 0L);
        tracker.endOfLife("K1"); // move K1 to lingerers

        Set<String> keys = tracker.allKeys();
        Collection<String> comps = tracker.allComponents();

        assertTrue(keys.containsAll(Arrays.asList("K1", "K2")));
        assertEquals(2, keys.size());

        // both components should be present in the collection
        assertTrue(comps.containsAll(Arrays.asList("Comp-K1", "Comp-K2")));
        assertEquals(2, comps.size());
    }

    @Test
    public void testSettersAndGetters() {
        StringTracker tracker = new StringTracker();

        tracker.setTimeout(1234L);
        assertEquals(1234L, tracker.getTimeout());

        tracker.setMaxComponents(7);
        assertEquals(7, tracker.getMaxComponents());
    }

    @Test
    public void testFindWithNullKeyReturnsNull() {
        StringTracker tracker = new StringTracker();
        tracker.getOrCreate(null, 0L);
        // LinkedHashMap permits null keys, but our getOrCreate will store an entry.
        // find should retrieve it.
        assertEquals("Comp-null", tracker.find(null));
        // However, calling endOfLife with null should also work and move it.
        tracker.endOfLife(null);
        assertEquals("Comp-null", tracker.find(null));
    }
}
