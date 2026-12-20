package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class AbstractComponentTrackerTest {

    /**
     * Simple concrete implementation of AbstractComponentTracker for testing.
     * Components are simple Strings. A component is considered stale if its
     * value equals the literal "stale".
     */
    static class TestTracker extends AbstractComponentTracker<String> {
        // keep track of components that were processed prior to removal
        final List<String> removedComponents = new ArrayList<>();

        @Override
        protected void processPriorToRemoval(String component) {
            removedComponents.add(component);
        }

        @Override
        protected String buildComponent(String key) {
            // for a special key "bad" we return a stale component
            if ("bad".equals(key)) {
                return "stale";
            }
            return "comp-" + key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            return "stale".equals(c);
        }
    }

    /**
     * Helper to obtain a timestamp far in the future relative to the current
     * system time, useful for timeout based tests.
     */
    private long future(long millisFromNow) {
        return System.currentTimeMillis() + millisFromNow;
    }

    @Test
    public void testGetOrCreateCreatesAndFindsComponent() {
        TestTracker tracker = new TestTracker();
        String key = "alpha";
        long ts = System.currentTimeMillis();

        String created = tracker.getOrCreate(key, ts);
        assertEquals("comp-alpha", created);

        String found = tracker.find(key);
        assertEquals(created, found);
        assertEquals(1, tracker.getComponentCount());
    }

    @Test
    public void testGetOrCreateUpdatesTimestamp() {
        TestTracker tracker = new TestTracker();
        String key = "beta";
        long ts1 = System.currentTimeMillis();
        tracker.setTimeout(5_000); // 5 seconds

        tracker.getOrCreate(key, ts1);
        // advance time but still within timeout -> component should stay
        tracker.removeStaleComponents(ts1 + 4_000);
        assertNotNull(tracker.find(key));

        // update timestamp to a later moment
        long ts2 = ts1 + 10_000;
        tracker.getOrCreate(key, ts2);

        // now a time that is after the new timestamp + timeout should remove it
        tracker.removeStaleComponents(ts2 + 6_000);
        assertNull(tracker.find(key));
        assertTrue(tracker.removedComponents.contains("comp-beta"));
    }

    @Test
    public void testEndOfLifeMovesComponentToLingerersAndEventuallyRemoves() {
        TestTracker tracker = new TestTracker();
        String key = "gamma";
        long ts = System.currentTimeMillis();

        tracker.getOrCreate(key, ts);
        assertEquals(1, tracker.getComponentCount());

        tracker.endOfLife(key);
        // component should still be present (now in lingerers)
        assertNotNull(tracker.find(key));
        assertEquals(1, tracker.getComponentCount());

        // before lingering timeout, component must stay
        long beforeLingering = ts + AbstractComponentTracker.LINGERING_TIMEOUT - 1_000;
        tracker.removeStaleComponents(beforeLingering);
        assertNotNull(tracker.find(key));

        // after lingering timeout, it should be removed
        long afterLingering = ts + AbstractComponentTracker.LINGERING_TIMEOUT + 1_000;
        // ensure enough time passed since last removal iteration
        tracker.removeStaleComponents(afterLingering);
        assertNull(tracker.find(key));
        assertTrue(tracker.removedComponents.contains("comp-gamma"));
    }

    @Test
    public void testRemoveStaleComponentsByTimeout() {
        TestTracker tracker = new TestTracker();
        tracker.setTimeout(2_000); // 2 seconds
        String key = "delta";
        long ts = System.currentTimeMillis();

        tracker.getOrCreate(key, ts);
        // fast forward beyond timeout
        long now = ts + 3_000;
        tracker.removeStaleComponents(now);
        assertNull(tracker.find(key));
        assertTrue(tracker.removedComponents.contains("comp-delta"));
    }

    @Test
    public void testRemoveStaleComponentsByStaleFlag() {
        TestTracker tracker = new TestTracker();
        tracker.setTimeout(10_000); // long timeout, should not matter
        String key = "bad"; // buildComponent will return "stale"
        long ts = System.currentTimeMillis();

        tracker.getOrCreate(key, ts);
        assertEquals("stale", tracker.find(key));

        // ensure enough time elapsed for removal iteration
        long now = ts + 1_500; // > WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS
        tracker.removeStaleComponents(now);
        assertNull(tracker.find(key));
        assertTrue(tracker.removedComponents.contains("stale"));
    }

    @Test
    public void testRemoveExcedentComponentsRespectsMaxComponents() {
        TestTracker tracker = new TestTracker();
        tracker.setMaxComponents(2);

        long base = System.currentTimeMillis();
        tracker.getOrCreate("one", base);
        tracker.getOrCreate("two", base + 10);
        tracker.getOrCreate("three", base + 20);

        assertEquals(3, tracker.getComponentCount());

        // trigger removal; ensure enough time passed
        tracker.removeStaleComponents(base + 2_000);
        // only two most recent entries ("two" and "three") should remain
        Set<String> remainingKeys = tracker.allKeys();
        assertFalse(remainingKeys.contains("one"));
        assertTrue(remainingKeys.containsAll(Arrays.asList("two", "three")));
        assertEquals(2, tracker.getComponentCount());
        // "one" should have been processed prior to removal
        assertTrue(tracker.removedComponents.contains("comp-one"));
    }

    @Test
    public void testRemoveStaleComponentsTooSoonIsIgnored() {
        TestTracker tracker = new TestTracker();
        tracker.setTimeout(1_000);
        String key = "epsilon";
        long ts = System.currentTimeMillis();

        tracker.getOrCreate(key, ts);
        long now1 = ts + 500; // less than WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS
        tracker.removeStaleComponents(now1);
        // component should still be present
        assertNotNull(tracker.find(key));

        // now wait enough time and call again
        long now2 = ts + 2_000;
        tracker.removeStaleComponents(now2);
        // component should be removed due to timeout
        assertNull(tracker.find(key));
        assertTrue(tracker.removedComponents.contains("comp-epsilon"));
    }

    @Test
    public void testAllKeysAndAllComponentsIncludeBothMaps() {
        TestTracker tracker = new TestTracker();
        long ts = System.currentTimeMillis();

        tracker.getOrCreate("zeta", ts);
        tracker.getOrCreate("eta", ts + 10);
        tracker.endOfLife("zeta");

        Set<String> keys = tracker.allKeys();
        Collection<String> comps = tracker.allComponents();

        assertEquals(new HashSet<>(Arrays.asList("zeta", "eta")), keys);
        // components should be "comp-eta" (live) and "comp-zeta" (lingering)
        assertTrue(comps.containsAll(Arrays.asList("comp-eta", "comp-zeta")));
        assertEquals(2, comps.size());
    }

    @Test
    public void testGetSetTimeoutAndMaxComponents() {
        TestTracker tracker = new TestTracker();
        tracker.setTimeout(12345L);
        tracker.setMaxComponents(7);

        assertEquals(12345L, tracker.getTimeout());
        assertEquals(7, tracker.getMaxComponents());
    }

    @Test
    public void testEndOfLifeOnNonExistingKeyDoesNothing() {
        TestTracker tracker = new TestTracker();
        tracker.endOfLife("nonexistent");
        // No exception, component count stays zero
        assertEquals(0, tracker.getComponentCount());
        assertTrue(tracker.removedComponents.isEmpty());
    }
}
