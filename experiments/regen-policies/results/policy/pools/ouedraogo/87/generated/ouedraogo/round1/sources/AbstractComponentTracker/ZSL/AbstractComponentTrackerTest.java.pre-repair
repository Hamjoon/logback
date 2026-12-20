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
    private static class SimpleStringTracker extends AbstractComponentTracker<String> {
        // keep track of components that have been processed prior to removal
        final List<String> removedComponents = new ArrayList<>();

        @Override
        protected void processPriorToRemoval(String component) {
            removedComponents.add(component);
        }

        @Override
        protected String buildComponent(String key) {
            return "comp-" + key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // only a component equal to the literal "stale" is considered stale
            return "stale".equals(c);
        }
    }

    /**
     * Variant where the built component is exactly the key, allowing us to
     * test {@link #isComponentStale(Object)} behaviour.
     */
    private static class StaleAwareTracker extends AbstractComponentTracker<String> {
        final List<String> removedComponents = new ArrayList<>();

        @Override
        protected void processPriorToRemoval(String component) {
            removedComponents.add(component);
        }

        @Override
        protected String buildComponent(String key) {
            // component == key so that {@code isComponentStale} can recognise it
            return key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            return "stale".equals(c);
        }
    }

    @Test
    public void testGetOrCreateCreatesComponentAndFindWorks() {
        SimpleStringTracker tracker = new SimpleStringTracker();
        long ts = 1000L;
        String comp = tracker.getOrCreate("alpha", ts);
        assertEquals("comp-alpha", comp);
        assertSame(comp, tracker.find("alpha"));
        assertEquals(1, tracker.getComponentCount());
        assertTrue(tracker.allKeys().contains("alpha"));
        assertTrue(tracker.allComponents().contains(comp));
    }

    @Test
    public void testGetOrCreateUpdatesTimestampAndTimeoutRemoval() {
        SimpleStringTracker tracker = new SimpleStringTracker();
        tracker.setTimeout(500L); // 0.5 seconds
        long ts = 1000L;
        tracker.getOrCreate("beta", ts);
        // simulate time after timeout
        long now = ts + 600L;
        tracker.removeStaleComponents(now);
        assertNull(tracker.find("beta"));
        assertEquals(0, tracker.getComponentCount());
        assertTrue(tracker.removedComponents.contains("comp-beta"));
    }

    @Test
    public void testEndOfLifeMovesComponentToLingerersAndLingeringTimeoutRemovesIt() {
        SimpleStringTracker tracker = new SimpleStringTracker();
        tracker.setTimeout(AbstractComponentTracker.LINGERING_TIMEOUT * 2); // make normal timeout irrelevant
        tracker.getOrCreate("gamma", 0L);
        tracker.endOfLife("gamma");
        // component should still be findable because find checks both maps
        assertNotNull(tracker.find("gamma"));
        // now advance time past lingering timeout
        long now = AbstractComponentTracker.LINGERING_TIMEOUT + 1;
        tracker.removeStaleComponents(now);
        assertNull(tracker.find("gamma"));
        assertEquals(0, tracker.getComponentCount());
        assertTrue(tracker.removedComponents.contains("comp-gamma"));
    }

    @Test
    public void testRemoveExcessComponentsRespectsMaxComponents() {
        SimpleStringTracker tracker = new SimpleStringTracker();
        tracker.setMaxComponents(2);
        tracker.getOrCreate("k1", 0L);
        tracker.getOrCreate("k2", 0L);
        tracker.getOrCreate("k3", 0L);
        assertEquals(3, tracker.getComponentCount());

        // first removal iteration (should be allowed)
        tracker.removeStaleComponents(2000L);
        assertEquals(2, tracker.getComponentCount());
        // k1 was the least‑recently accessed (insertion order), so it must be removed
        assertTrue(tracker.removedComponents.contains("comp-k1"));
        assertFalse(tracker.removedComponents.contains("comp-k2"));
        assertFalse(tracker.removedComponents.contains("comp-k3"));
    }

    @Test
    public void testIsTooSoonForRemovalIterationPreventsRepeatedRuns() {
        SimpleStringTracker tracker = new SimpleStringTracker();
        tracker.setTimeout(0L); // component becomes stale immediately
        tracker.getOrCreate("delta", 0L);

        // First call: too soon (lastCheck == 0, now == 0)
        tracker.removeStaleComponents(0L);
        // component should still be present because removal was skipped
        assertNotNull(tracker.find("delta"));
        assertTrue(tracker.removedComponents.isEmpty());

        // Second call after enough time has passed
        tracker.removeStaleComponents(AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1);
        assertNull(tracker.find("delta"));
        assertTrue(tracker.removedComponents.contains("comp-delta"));
    }

    @Test
    public void testComponentStaleViaIsComponentStaleIsRemovedEvenIfNotTimedOut() {
        StaleAwareTracker tracker = new StaleAwareTracker();
        // Build a component that is considered stale by the overridden method
        tracker.getOrCreate("stale", 0L);
        assertNotNull(tracker.find("stale"));

        // Advance time beyond the regular timeout but before lingering timeout;
        // removal should happen because the component is declared stale.
        long now = AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(now);
        assertNull(tracker.find("stale"));
        assertTrue(tracker.removedComponents.contains("stale"));
    }

    @Test
    public void testAllKeysAndAllComponentsAggregateBothMaps() {
        SimpleStringTracker tracker = new SimpleStringTracker();
        tracker.getOrCreate("one", 0L);
        tracker.getOrCreate("two", 0L);
        tracker.endOfLife("one"); // moves "one" to lingerersMap

        Set<String> keys = tracker.allKeys();
        Collection<String> components = tracker.allComponents();

        assertEquals(2, keys.size());
        assertTrue(keys.containsAll(Arrays.asList("one", "two")));

        assertEquals(2, components.size());
        assertTrue(components.containsAll(Arrays.asList("comp-one", "comp-two")));
    }

    @Test
    public void testEntryEqualsAndHashCodeBehaviour() {
        // Directly instantiate the private static Entry class via reflection
        try {
            java.lang.reflect.Constructor<AbstractComponentTracker.Entry> ctor =
                    AbstractComponentTracker.Entry.class.getDeclaredConstructor(String.class, Object.class, long.class);
            ctor.setAccessible(true);
            AbstractComponentTracker.Entry<String> e1 = ctor.newInstance("k", "v", 0L);
            AbstractComponentTracker.Entry<String> e2 = ctor.newInstance("k", "v", 123L);
            AbstractComponentTracker.Entry<String> e3 = ctor.newInstance("k2", "v", 0L);
            // Equality based on key and component only
            assertEquals(e1, e2);
            assertEquals(e1.hashCode(), e2.hashCode());
            assertNotEquals(e1, e3);
            assertEquals("(k, v)", e1.toString());
        } catch (Exception ex) {
            fail("Reflection on Entry failed: " + ex);
        }
    }
}
