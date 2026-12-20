package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AbstractComponentTrackerTest {

    /**
     * Simple concrete implementation of {@link AbstractComponentTracker}
     * that works with {@link String} components.
     */
    private static class TestTracker extends AbstractComponentTracker<String> {

        /** components that have been processed prior to removal */
        private final List<String> removedComponents = new ArrayList<>();

        /** components that should be reported as stale by {@link #isComponentStale(String)} */
        private final Set<String> staleComponents = new HashSet<>();

        @Override
        protected void processPriorToRemoval(String component) {
            removedComponents.add(component);
        }

        @Override
        protected String buildComponent(String key) {
            // simple deterministic component representation
            return "comp-" + key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // a component is stale iff it has been explicitly marked so
            return staleComponents.contains(c);
        }

        /** Helper to mark a component as stale for the next removal pass */
        void markStale(String component) {
            staleComponents.add(component);
        }

        List<String> getRemovedComponents() {
            return removedComponents;
        }
    }

    @Test
    public void testGetOrCreateCreatesComponentAndFindWorks() {
        TestTracker tracker = new TestTracker();
        long ts = System.currentTimeMillis();

        String comp = tracker.getOrCreate("A", ts);
        assertEquals("comp-A", comp);
        assertEquals(comp, tracker.find("A"));
        assertEquals(1, tracker.getComponentCount());
    }

    @Test
    public void testFindReturnsNullWhenKeyAbsent() {
        TestTracker tracker = new TestTracker();
        assertNull(tracker.find("nonexistent"));
    }

    @Test
    public void testEndOfLifeMovesComponentToLingerers() {
        TestTracker tracker = new TestTracker();
        long ts = System.currentTimeMillis();

        tracker.getOrCreate("B", ts);
        assertTrue(tracker.liveMap.containsKey("B"));
        assertFalse(tracker.lingerersMap.containsKey("B"));

        tracker.endOfLife("B");
        assertFalse(tracker.liveMap.containsKey("B"));
        assertTrue(tracker.lingerersMap.containsKey("B"));

        Set<String> allKeys = tracker.allKeys();
        assertThat(allKeys, hasItem("B"));
        assertEquals(1, tracker.getComponentCount());
    }

    @Test
    public void testRemoveStaleComponentsByTimeout() {
        TestTracker tracker = new TestTracker();
        // set a very short timeout (1 second)
        tracker.setTimeout(1000L);
        long now = System.currentTimeMillis();

        // component created 2 seconds ago -> should be stale by timeout
        tracker.getOrCreate("C", now - 2000L);
        assertEquals(1, tracker.getComponentCount());

        // first removal iteration always runs because lastCheck == 0
        tracker.removeStaleComponents(now);
        assertEquals(0, tracker.getComponentCount());
        assertThat(tracker.getRemovedComponents(), contains("comp-C"));
    }

    @Test
    public void testRemoveStaleComponentsByStaleFlag() {
        TestTracker tracker = new TestTracker();
        tracker.setTimeout(10_000L); // large enough not to timeout
        long now = System.currentTimeMillis();

        String comp = tracker.getOrCreate("D", now);
        tracker.markStale(comp); // component reports itself as stale

        tracker.removeStaleComponents(now);
        assertEquals(0, tracker.getComponentCount());
        assertThat(tracker.getRemovedComponents(), contains(comp));
    }

    @Test
    public void testRemoveStaleComponentsFromLingerersAfterLingeringTimeout() {
        TestTracker tracker = new TestTracker();
        long oldTs = System.currentTimeMillis() - (AbstractComponentTracker.LINGERING_TIMEOUT + 1000L);

        tracker.getOrCreate("E", oldTs);
        tracker.endOfLife("E"); // moves to lingerers, timestamp unchanged

        // Ensure enough time passed for removal iteration
        long now = System.currentTimeMillis() + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(now);

        assertEquals(0, tracker.getComponentCount());
        assertThat(tracker.getRemovedComponents(), contains("comp-E"));
    }

    @Test
    public void testRemoveExcedentComponentsRespectsMaxComponents() {
        TestTracker tracker = new TestTracker();
        tracker.setMaxComponents(2);
        long now = System.currentTimeMillis();

        tracker.getOrCreate("K1", now);
        tracker.getOrCreate("K2", now);
        tracker.getOrCreate("K3", now); // third component exceeds max

        assertEquals(3, tracker.getComponentCount());

        // trigger removal; first call passes the "too soon" check
        tracker.removeStaleComponents(now + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1);

        // After removal we should have exactly maxComponents left
        assertEquals(2, tracker.getComponentCount());

        // The eldest entry ("K1") must have been removed
        assertFalse(tracker.allKeys().contains("K1"));
        assertThat(tracker.getRemovedComponents(), contains("comp-K1"));
    }

    @Test
    public void testAllKeysAndAllComponentsCombineLiveAndLingerers() {
        TestTracker tracker = new TestTracker();
        long now = System.currentTimeMillis();

        tracker.getOrCreate("X", now);
        tracker.getOrCreate("Y", now);
        tracker.endOfLife("Y"); // Y moves to lingerers

        Set<String> keys = tracker.allKeys();
        assertThat(keys, containsInAnyOrder("X", "Y"));

        Collection<String> components = tracker.allComponents();
        assertThat(components, containsInAnyOrder("comp-X", "comp-Y"));
    }

    @Test
    public void testTimeoutAndMaxComponentsGettersAndSetters() {
        TestTracker tracker = new TestTracker();

        tracker.setTimeout(12345L);
        assertEquals(12345L, tracker.getTimeout());

        tracker.setMaxComponents(77);
        assertEquals(77, tracker.getMaxComponents());
    }

    @Test
    public void testIsTooSoonForRemovalIterationPreventsFrequentCalls() {
        TestTracker tracker = new TestTracker();
        long now = System.currentTimeMillis();

        // First call should run
        tracker.removeStaleComponents(now);
        assertTrue(tracker.lastCheck > 0);

        // Second call with a timestamp less than WAIT_BETWEEN... should be ignored
        long tooSoon = now + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS - 10;
        tracker.removeStaleComponents(tooSoon);
        // No additional removal should have happened; component count unchanged (still 0)
        assertEquals(0, tracker.getComponentCount());
    }
}
