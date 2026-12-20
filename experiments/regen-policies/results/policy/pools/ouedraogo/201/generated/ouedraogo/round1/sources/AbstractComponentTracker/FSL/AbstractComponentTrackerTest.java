package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class AbstractComponentTrackerTest {

    /**
     * Concrete implementation of AbstractComponentTracker that works with {@link String}
     * components.  It records every component passed to {@code processPriorToRemoval}
     * so that the test can verify that removal actually happened.
     */
    private static class StringTracker extends AbstractComponentTracker<String> {
        final List<String> removed = new ArrayList<>();

        @Override
        protected void processPriorToRemoval(String component) {
            removed.add(component);
        }

        @Override
        protected String buildComponent(String key) {
            // For simplicity the component is just the key itself
            return key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // No component is considered stale by itself in these tests
            return false;
        }
    }

    /**
     * Helper that creates a timestamp that is {@code delta} milliseconds in the past
     * relative to the current system time.
     */
    private long past(long delta) {
        return System.currentTimeMillis() - delta;
    }

    @Test
    public void testGetOrCreateAndFind() {
        StringTracker tracker = new StringTracker();

        long ts = System.currentTimeMillis();
        String comp = tracker.getOrCreate("key1", ts);
        assertEquals("key1", comp);
        assertEquals(1, tracker.getComponentCount());

        // find should return the same instance
        assertSame(comp, tracker.find("key1"));
    }

    @Test
    public void testComponentCountReflectsBothMaps() {
        StringTracker tracker = new StringTracker();

        tracker.getOrCreate("a", System.currentTimeMillis());
        tracker.getOrCreate("b", System.currentTimeMillis());
        assertEquals(2, tracker.getComponentCount());

        // move one to lingerers
        tracker.endOfLife("a");
        assertEquals(2, tracker.getComponentCount()); // still counted
    }

    @Test
    public void testEndOfLifeMovesComponentToLingerers() {
        StringTracker tracker = new StringTracker();

        tracker.getOrCreate("alpha", System.currentTimeMillis());
        assertEquals(1, tracker.getComponentCount());

        tracker.endOfLife("alpha");
        // component is still findable (searches both maps)
        assertEquals("alpha", tracker.find("alpha"));
        // still counted
        assertEquals(1, tracker.getComponentCount());

        // after lingering timeout, it should be removed
        long now = System.currentTimeMillis() + AbstractComponentTracker.LINGERING_TIMEOUT + 1;
        tracker.removeStaleComponents(now);
        assertNull(tracker.find("alpha"));
        assertEquals(0, tracker.getComponentCount());
        // verify processPriorToRemoval was invoked
        assertTrue(tracker.removed.contains("alpha"));
    }

    @Test
    public void testRemoveStaleByTimeout() {
        StringTracker tracker = new StringTracker();

        // set a very short timeout (1 second)
        tracker.setTimeout(1_000L);
        long oldTs = past(2_000L); // 2 seconds ago -> should be stale

        tracker.getOrCreate("old", oldTs);
        assertEquals(1, tracker.getComponentCount());

        // invoke removal (ensure enough time passed since last check)
        long now = System.currentTimeMillis() + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(now);

        // component must be gone
        assertNull(tracker.find("old"));
        assertEquals(0, tracker.getComponentCount());
        assertTrue(tracker.removed.contains("old"));
    }

    @Test
    public void testRemoveExcedentComponentsRespectsMaxComponents() {
        StringTracker tracker = new StringTracker();

        // Limit to 2 components
        tracker.setMaxComponents(2);

        // Create three components
        tracker.getOrCreate("first", System.currentTimeMillis());
        tracker.getOrCreate("second", System.currentTimeMillis());
        tracker.getOrCreate("third", System.currentTimeMillis());

        // At this point 3 live components exist
        assertEquals(3, tracker.getComponentCount());

        // Force a removal iteration (wait interval elapsed)
        long now = System.currentTimeMillis() + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(now);

        // The *least recently accessed* entry ("first") should have been removed
        assertNull(tracker.find("first"));
        assertNotNull(tracker.find("second"));
        assertNotNull(tracker.find("third"));

        // Exactly one component must have been processed for removal
        assertEquals(1, tracker.removed.size());
        assertTrue(tracker.removed.contains("first"));
    }

    @Test
    public void testAllKeysAndAllComponents() {
        StringTracker tracker = new StringTracker();

        tracker.getOrCreate("k1", System.currentTimeMillis());
        tracker.getOrCreate("k2", System.currentTimeMillis());

        tracker.endOfLife("k1"); // move k1 to lingerers

        Set<String> keys = tracker.allKeys();
        assertEquals(new HashSet<>(Arrays.asList("k1", "k2")), keys);

        Collection<String> comps = tracker.allComponents();
        // order is not guaranteed, verify content via a Set
        assertEquals(new HashSet<>(Arrays.asList("k1", "k2")), new HashSet<>(comps));
    }

    @Test
    public void testRemovalIterationTimingPreventsTooFrequentRuns() {
        StringTracker tracker = new StringTracker();

        tracker.getOrCreate("x", System.currentTimeMillis());

        long now = System.currentTimeMillis();
        // First removal should run (nothing to remove but updates lastCheck)
        tracker.removeStaleComponents(now);

        // Immediately call again – should be considered "too soon"
        tracker.removeStaleComponents(now + 10); // 10 ms later

        // No additional removal should have happened; removed list still empty
        assertTrue(tracker.removed.isEmpty());

        // After waiting the required interval, removal runs again
        long later = now + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(later);
        // Still nothing to remove, but method was allowed to run (no exception)
        assertTrue(tracker.removed.isEmpty());
    }

    @Test
    public void testTimeoutGetterAndSetter() {
        StringTracker tracker = new StringTracker();
        long original = tracker.getTimeout();
        long newTimeout = original + 5_000L;
        tracker.setTimeout(newTimeout);
        assertEquals(newTimeout, tracker.getTimeout());
    }

    @Test
    public void testMaxComponentsGetterAndSetter() {
        StringTracker tracker = new StringTracker();
        int original = tracker.getMaxComponents();
        int newMax = original + 10;
        tracker.setMaxComponents(newMax);
        assertEquals(newMax, tracker.getMaxComponents());
    }

    @Test
    public void testEntryEqualsAndHashCode() {
        // Directly exercise the private static Entry class via reflection
        // (allowed because it is a static nested class and visible inside this test)
        AbstractComponentTracker.Entry<String> e1 = new AbstractComponentTracker.Entry<>("k", "v", 0L);
        AbstractComponentTracker.Entry<String> e2 = new AbstractComponentTracker.Entry<>("k", "v", 123L);
        AbstractComponentTracker.Entry<String> e3 = new AbstractComponentTracker.Entry<>("k2", "v", 0L);

        // Equality ignores timestamp
        assertEquals(e1, e2);
        assertNotEquals(e1, e3);

        // hashCode is based solely on the key
        assertEquals("k".hashCode(), e1.hashCode());
        assertEquals(e1.hashCode(), e2.hashCode());
        assertNotEquals(e1.hashCode(), e3.hashCode());

        // toString format
        assertEquals("(k, v)", e1.toString());
    }
}
