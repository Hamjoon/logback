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
    private static class StringComponentTracker extends AbstractComponentTracker<String> {
        // keep track of components that were processed prior to removal
        final List<String> removedComponents = new ArrayList<>();
        // allow a test to mark a component as stale
        final Set<String> staleComponents = new HashSet<>();

        @Override
        protected void processPriorToRemoval(String component) {
            removedComponents.add(component);
        }

        @Override
        protected String buildComponent(String key) {
            // simple deterministic component – useful for assertions
            return "comp-" + key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            return staleComponents.contains(c);
        }
    }

    @Test
    public void testGetOrCreateAndFind() {
        StringComponentTracker tracker = new StringComponentTracker();
        long ts = 0L;
        String comp = tracker.getOrCreate("alpha", ts);
        assertEquals("comp-alpha", comp);
        assertEquals(1, tracker.getComponentCount());

        // find should retrieve the same instance
        assertSame(comp, tracker.find("alpha"));
        // unknown key returns null
        assertNull(tracker.find("unknown"));
    }

    @Test
    public void testEndOfLifeMovesToLingerers() {
        StringComponentTracker tracker = new StringComponentTracker();
        tracker.getOrCreate("beta", 0L);
        assertEquals(1, tracker.getComponentCount());

        tracker.endOfLife("beta");
        // after endOfLife the key should still be findable (searches both maps)
        assertEquals("comp-beta", tracker.find("beta"));
        // but it must now be in the lingerers map, not in live map
        assertFalse(tracker.liveMap.containsKey("beta"));
        assertTrue(tracker.lingerersMap.containsKey("beta"));
        // component count stays the same
        assertEquals(1, tracker.getComponentCount());

        // allKeys should contain the key
        assertThat(tracker.allKeys(), hasItem("beta"));
        // allComponents should contain the component
        assertThat(tracker.allComponents(), hasItem("comp-beta"));
    }

    @Test
    public void testRemoveStaleByTimeout() {
        StringComponentTracker tracker = new StringComponentTracker();
        // set a short timeout (1 second)
        tracker.setTimeout(1 * CoreConstants.MILLIS_IN_ONE_SECOND);
        long ts = 0L;
        tracker.getOrCreate("gamma", ts);
        assertEquals(1, tracker.getComponentCount());

        // first removal attempt – should succeed because enough time has passed
        long now = ts + 2 * CoreConstants.MILLIS_IN_ONE_SECOND; // > timeout
        tracker.removeStaleComponents(now);
        // component must be removed from live map
        assertNull(tracker.find("gamma"));
        assertEquals(0, tracker.getComponentCount());
        // processPriorToRemoval must have been invoked
        assertThat(tracker.removedComponents, contains("comp-gamma"));
    }

    @Test
    public void testRemoveStaleByLingering() {
        StringComponentTracker tracker = new StringComponentTracker();
        // put a component into lingerers with an old timestamp
        long oldTs = - (AbstractComponentTracker.LINGERING_TIMEOUT + 1);
        tracker.getOrCreate("delta", 0L);
        tracker.endOfLife("delta");
        // manually adjust the timestamp inside the Entry (access via map)
        AbstractComponentTracker.Entry<String> entry = tracker.lingerersMap.get("delta");
        entry.setTimestamp(oldTs);

        // now trigger removal – must respect the wait interval
        long now = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(now);
        // component should be gone
        assertNull(tracker.find("delta"));
        assertEquals(0, tracker.getComponentCount());
        assertThat(tracker.removedComponents, contains("comp-delta"));
    }

    @Test
    public void testMaxComponentsExcedentRemoval() {
        StringComponentTracker tracker = new StringComponentTracker();
        tracker.setMaxComponents(2); // allow only two live components

        // insert three components; they will be ordered by access (insertion order here)
        tracker.getOrCreate("one", 0L);
        tracker.getOrCreate("two", 0L);
        tracker.getOrCreate("three", 0L);
        assertEquals(3, tracker.getComponentCount());

        // trigger removal – should drop the eldest ("one")
        long now = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(now);

        assertNull(tracker.find("one"));
        assertNotNull(tracker.find("two"));
        assertNotNull(tracker.find("three"));
        assertEquals(2, tracker.getComponentCount());
        // only the eldest component should have been processed prior to removal
        assertThat(tracker.removedComponents, contains("comp-one"));
    }

    @Test
    public void testRemovalIterationTiming() {
        StringComponentTracker tracker = new StringComponentTracker();
        tracker.setTimeout(0L); // make any component immediately stale
        tracker.getOrCreate("e1", 0L);
        tracker.getOrCreate("e2", 0L);
        assertEquals(2, tracker.getComponentCount());

        long firstNow = 1000L;
        tracker.removeStaleComponents(firstNow);
        // both components should be removed
        assertEquals(0, tracker.getComponentCount());
        assertThat(tracker.removedComponents, containsInAnyOrder("comp-e1", "comp-e2"));

        // attempt a second removal too soon – should be ignored
        tracker.removedComponents.clear();
        long secondNow = firstNow + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS - 1;
        tracker.removeStaleComponents(secondNow);
        // no additional removals
        assertTrue(tracker.removedComponents.isEmpty());
    }

    @Test
    public void testAllKeysAndAllComponents() {
        StringComponentTracker tracker = new StringComponentTracker();
        tracker.getOrCreate("k1", 0L);
        tracker.getOrCreate("k2", 0L);
        tracker.endOfLife("k1"); // move k1 to lingerers

        Set<String> keys = tracker.allKeys();
        assertThat(keys, containsInAnyOrder("k1", "k2"));

        Collection<String> components = tracker.allComponents();
        assertThat(components, containsInAnyOrder("comp-k1", "comp-k2"));
    }

    @Test
    public void testStaleComponentFlag() {
        StringComponentTracker tracker = new StringComponentTracker();
        tracker.getOrCreate("staleKey", 0L);
        // mark component as stale via the test hook
        tracker.staleComponents.add("comp-staleKey");

        long now = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(now);

        // component should be removed because isComponentStale returned true
        assertNull(tracker.find("staleKey"));
        assertThat(tracker.removedComponents, contains("comp-staleKey"));
    }
}
