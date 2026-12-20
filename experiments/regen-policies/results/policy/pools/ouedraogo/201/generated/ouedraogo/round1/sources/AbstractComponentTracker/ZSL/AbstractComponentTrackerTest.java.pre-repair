package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AbstractComponentTrackerTest {

    /** Simple component used for testing. */
    static class DummyComponent {
        final String key;
        boolean stale;

        DummyComponent(String key) {
            this.key = key;
        }

        void setStale(boolean stale) {
            this.stale = stale;
        }

        boolean isStale() {
            return stale;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof DummyComponent)) return false;
            DummyComponent that = (DummyComponent) o;
            return Objects.equals(key, that.key);
        }

        @Override
        public int hashCode() {
            return Objects.hash(key);
        }

        @Override
        public String toString() {
            return "DummyComponent{" + "key='" + key + '\'' + '}';
        }
    }

    /** Concrete implementation of the abstract tracker for testing. */
    static class TestComponentTracker extends AbstractComponentTracker<DummyComponent> {
        final List<DummyComponent> removedComponents = new ArrayList<>();

        @Override
        protected void processPriorToRemoval(DummyComponent component) {
            removedComponents.add(component);
        }

        @Override
        protected DummyComponent buildComponent(String key) {
            return new DummyComponent(key);
        }

        @Override
        protected boolean isComponentStale(DummyComponent c) {
            return c.isStale();
        }

        /** Helper to expose internal maps for assertions (read‑only). */
        Map<String, Entry<DummyComponent>> liveEntries() {
            return Collections.unmodifiableMap(liveMap);
        }

        Map<String, Entry<DummyComponent>> lingerEntries() {
            return Collections.unmodifiableMap(lingerersMap);
        }
    }

    /** Helper to create a deterministic timestamp. */
    private long ts(long offset) {
        return 1_000L + offset;
    }

    @Test
    public void testGetOrCreateCreatesAndFindsComponent() {
        TestComponentTracker tracker = new TestComponentTracker();

        DummyComponent c1 = tracker.getOrCreate("alpha", ts(0));
        assertNotNull(c1);
        assertEquals("alpha", c1.key);

        // find should locate the same instance
        DummyComponent found = tracker.find("alpha");
        assertSame(c1, found);

        // component count must be 1 and allKeys must contain the key
        assertEquals(1, tracker.getComponentCount());
        assertThat(tracker.allKeys(), containsInAnyOrder("alpha"));
        assertThat(tracker.allComponents(), contains(c1));
    }

    @Test
    public void testGetOrCreateUpdatesTimestampAndTimeoutRemoval() {
        TestComponentTracker tracker = new TestComponentTracker();
        tracker.setTimeout(500L); // 0.5 seconds

        // create component with old timestamp
        DummyComponent c = tracker.getOrCreate("old", ts(-1000));
        assertEquals(1, tracker.getComponentCount());

        // invoke removal after enough time has passed
        long now = ts(2000); // far in the future
        tracker.removeStaleComponents(now);

        // component should have been removed (processPriorToRemoval called)
        assertEquals(0, tracker.getComponentCount());
        assertTrue(tracker.removedComponents.contains(c));
    }

    @Test
    public void testEndOfLifeMovesComponentToLingerersAndLaterRemovesIt() {
        TestComponentTracker tracker = new TestComponentTracker();

        DummyComponent c = tracker.getOrCreate("temp", ts(0));
        assertEquals(1, tracker.getComponentCount());
        assertThat(tracker.liveEntries().keySet(), hasItem("temp"));
        assertThat(tracker.lingerEntries().keySet(), not(hasItem("temp")));

        // move to lingering state
        tracker.endOfLife("temp");
        assertThat(tracker.liveEntries().keySet(), not(hasItem("temp")));
        assertThat(tracker.lingerEntries().keySet(), hasItem("temp"));
        // find should still work (searches both maps)
        assertSame(c, tracker.find("temp"));

        // after lingering timeout, component must be removed
        long now = ts(AbstractComponentTracker.LINGERING_TIMEOUT + 1);
        tracker.removeStaleComponents(now);
        assertEquals(0, tracker.getComponentCount());
        assertTrue(tracker.removedComponents.contains(c));
    }

    @Test
    public void testRemovalByExceedingMaxComponents() {
        TestComponentTracker tracker = new TestComponentTracker();
        tracker.setMaxComponents(2);
        tracker.setTimeout(10_000L); // long timeout to avoid timeout‑based removal

        DummyComponent c1 = tracker.getOrCreate("c1", ts(0));
        DummyComponent c2 = tracker.getOrCreate("c2", ts(10));
        DummyComponent c3 = tracker.getOrCreate("c3", ts(20));

        assertEquals(3, tracker.getComponentCount());

        // first removal iteration must be after WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS
        long now = ts(AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1);
        tracker.removeStaleComponents(now);

        // The oldest entry (c1) should have been removed to respect maxComponents=2
        assertEquals(2, tracker.getComponentCount());
        assertNull(tracker.find("c1"));
        assertNotNull(tracker.find("c2"));
        assertNotNull(tracker.find("c3"));
        assertTrue(tracker.removedComponents.contains(c1));
    }

    @Test
    public void testStaleByComponentFlag() {
        TestComponentTracker tracker = new TestComponentTracker();
        tracker.setTimeout(10_000L); // large timeout

        DummyComponent c = tracker.getOrCreate("flagged", ts(0));
        // mark component as stale via the flag
        c.setStale(true);

        long now = ts(1000);
        tracker.removeStaleComponents(now);

        // component must be removed despite timeout not elapsed
        assertEquals(0, tracker.getComponentCount());
        assertTrue(tracker.removedComponents.contains(c));
    }

    @Test
    public void testAllKeysAndAllComponentsAcrossMaps() {
        TestComponentTracker tracker = new TestComponentTracker();

        DummyComponent a = tracker.getOrCreate("a", ts(0));
        DummyComponent b = tracker.getOrCreate("b", ts(10));
        tracker.endOfLife("a"); // a goes to lingerers

        Set<String> keys = tracker.allKeys();
        Collection<DummyComponent> comps = tracker.allComponents();

        assertThat(keys, containsInAnyOrder("a", "b"));
        assertThat(comps, containsInAnyOrder(a, b));
    }

    @Test
    public void testGetSetTimeoutAndMaxComponents() {
        TestComponentTracker tracker = new TestComponentTracker();

        tracker.setTimeout(12345L);
        tracker.setMaxComponents(77);

        assertEquals(12345L, tracker.getTimeout());
        assertEquals(77, tracker.getMaxComponents());
    }

    @Test
    public void testIsTooSoonForRemovalIterationPreventsPrematureRemoval() {
        TestComponentTracker tracker = new TestComponentTracker();

        DummyComponent c = tracker.getOrCreate("early", ts(0));
        // First removal call – should happen because lastCheck is 0
        long firstNow = ts(AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1);
        tracker.removeStaleComponents(firstNow);
        assertTrue(tracker.removedComponents.contains(c));

        // Reset state for second scenario
        tracker = new TestComponentTracker();
        DummyComponent c2 = tracker.getOrCreate("second", ts(0));

        // Call removal twice within the wait interval – second call must be ignored
        tracker.removeStaleComponents(firstNow); // first removal (removes c2)
        tracker.removedComponents.clear();

        long tooSoonNow = firstNow + 500; // less than WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS
        tracker.removeStaleComponents(tooSoonNow);
        // No additional removal should have happened
        assertTrue(tracker.removedComponents.isEmpty());
    }
}
