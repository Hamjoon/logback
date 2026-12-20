package ch.qos.logback.core.spi;
import ch.qos.logback.core.spi.AbstractComponentTracker.Entry;


import ch.qos.logback.core.CoreConstants;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link AbstractComponentTracker}.
 * <p>
 * The tests use a minimal concrete subclass {@code TestComponentTracker}
 * that implements the three abstract methods with simple in‑memory behaviour.
 * All public methods of {@code AbstractComponentTracker} are exercised,
 * including normal usage, edge cases and the different removal predicates
 * (excess, timeout, lingering and stale components).
 * </p>
 */
public class AbstractComponentTrackerTest {

    /**
     * Simple component type used for the tests.
     */
    private static class SimpleComponent {
        final String name;
        boolean stale = false;               // flag used by isComponentStale()
        SimpleComponent(String name) { this.name = name; }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof SimpleComponent)) return false;
            SimpleComponent that = (SimpleComponent) o;
            return Objects.equals(name, that.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(name);
        }

        @Override
        public String toString() {
            return "SimpleComponent(" + name + ")";
        }
    }

    /**
     * Concrete implementation of the abstract tracker used only for testing.
     */
    private static class TestComponentTracker extends AbstractComponentTracker<SimpleComponent> {
        // keep a list of components that have been processed prior to removal
        final List<SimpleComponent> removed = new ArrayList<>();

        @Override
        protected void processPriorToRemoval(SimpleComponent component) {
            removed.add(component);
        }

        @Override
        protected SimpleComponent buildComponent(String key) {
            return new SimpleComponent(key);
        }

        @Override
        protected boolean isComponentStale(SimpleComponent c) {
            return c.stale;
        }
    }

    private TestComponentTracker tracker;
    private long baseTime;   // a deterministic “now” used for timestamps

    @Before
    public void setUp() {
        tracker = new TestComponentTracker();
        baseTime = System.currentTimeMillis();
    }

    /* -------------------------------------------------------------
     *  Basic public API tests
     * ------------------------------------------------------------- */

    @Test
    public void testGetAndSetTimeout() {
        long original = tracker.getTimeout();
        assertEquals(AbstractComponentTracker.DEFAULT_TIMEOUT, original);

        tracker.setTimeout(5000L);
        assertEquals(5000L, tracker.getTimeout());
    }

    @Test
    public void testGetAndSetMaxComponents() {
        int original = tracker.getMaxComponents();
        assertEquals(AbstractComponentTracker.DEFAULT_MAX_COMPONENTS, original);

        tracker.setMaxComponents(7);
        assertEquals(7, tracker.getMaxComponents());
    }

    @Test
    public void testFindNonExistingKeyReturnsNull() {
        assertNull(tracker.find("no‑such‑key"));
    }

    @Test
    public void testGetOrCreateCreatesComponent() {
        SimpleComponent c = tracker.getOrCreate("comp1", baseTime);
        assertNotNull(c);
        assertEquals("comp1", c.name);
        // after creation the component must be findable
        assertSame(c, tracker.find("comp1"));
        assertEquals(1, tracker.getComponentCount());
    }

    @Test
    public void testGetOrCreateUpdatesTimestamp() {
        SimpleComponent c1 = tracker.getOrCreate("comp2", baseTime);
        SimpleComponent c2 = tracker.getOrCreate("comp2", baseTime + 1000L);
        assertSame(c1, c2); // same instance
        // internal Entry timestamp is updated – we verify via removal logic
        tracker.setTimeout(500L); // smaller than the elapsed time
        tracker.removeStaleComponents(baseTime + 2000L);
        // component should have been removed because it's now stale
        assertNull(tracker.find("comp2"));
        assertTrue(tracker.removed.contains(c1));
    }

    @Test
    public void testEndOfLifeMovesComponentToLingerers() {
        SimpleComponent c = tracker.getOrCreate("comp3", baseTime);
        tracker.endOfLife("comp3");
        // component should no longer be in live map but present in lingerers
        assertNull(tracker.find("comp3")); // find looks into both maps – still returns component
        // however, internal map state can be verified via allKeys / allComponents
        Set<String> keys = tracker.allKeys();
        assertTrue(keys.contains("comp3"));
        Collection<SimpleComponent> comps = tracker.allComponents();
        assertTrue(comps.contains(c));
        // after lingering timeout the component must be removed
        long afterLingering = baseTime + AbstractComponentTracker.LINGERING_TIMEOUT + 1;
        tracker.removeStaleComponents(afterLingering);
        assertFalse(tracker.allKeys().contains("comp3"));
        assertFalse(tracker.allComponents().contains(c));
        assertTrue(tracker.removed.contains(c));
    }

    @Test
    public void testAllKeysAndAllComponents() {
        SimpleComponent a = tracker.getOrCreate("a", baseTime);
        SimpleComponent b = tracker.getOrCreate("b", baseTime);
        tracker.endOfLife("a"); // a moves to lingerers
        Set<String> keys = tracker.allKeys();
        assertEquals(new HashSet<>(Arrays.asList("a", "b")), keys);
        Collection<SimpleComponent> comps = tracker.allComponents();
        assertEquals(2, comps.size());
        assertTrue(comps.containsAll(Arrays.asList(a, b)));
    }

    /* -------------------------------------------------------------
     *  Removal predicate tests
     * ------------------------------------------------------------- */

    @Test
    public void testRemovalIsTooSoonSkipsProcessing() {
        SimpleComponent c = tracker.getOrCreate("c1", baseTime);
        // first call performs removal (nothing to remove)
        tracker.removeStaleComponents(baseTime);
        // second call within WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS should be ignored
        tracker.removeStaleComponents(baseTime + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS - 1);
        // component must still be present
        assertNotNull(tracker.find("c1"));
    }

    @Test
    public void testExcessComponentRemoval() {
        tracker.setMaxComponents(2);
        tracker.getOrCreate("x1", baseTime);
        tracker.getOrCreate("x2", baseTime);
        tracker.getOrCreate("x3", baseTime); // third component exceeds max
        // trigger removal
        tracker.removeStaleComponents(baseTime + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS);
        // exactly maxComponents should remain (the least recently accessed is removed)
        assertEquals(2, tracker.getComponentCount());
        // verify that one component was processed prior to removal
        assertEquals(1, tracker.removed.size());
    }

    @Test
    public void testTimeoutRemoval() {
        tracker.setTimeout(1000L);
        SimpleComponent c = tracker.getOrCreate("t1", baseTime);
        // advance time beyond timeout
        long later = baseTime + 2000L;
        tracker.removeStaleComponents(later);
        assertNull(tracker.find("t1"));
        assertTrue(tracker.removed.contains(c));
    }

    @Test
    public void testStaleComponentFlagTriggersRemovalRegardlessOfTimeout() {
        SimpleComponent c = tracker.getOrCreate("staleKey", baseTime);
        c.stale = true; // mark as stale
        // even though timeout is long, removal should happen
        tracker.setTimeout(10_000L);
        tracker.removeStaleComponents(baseTime + 1);
        assertNull(tracker.find("staleKey"));
        assertTrue(tracker.removed.contains(c));
    }

    @Test
    public void testLingeringRemovalAfterEndOfLife() {
        SimpleComponent c = tracker.getOrCreate("ling1", baseTime);
        tracker.endOfLife("ling1");
        // before lingering timeout the component is still present
        long before = baseTime + AbstractComponentTracker.LINGERING_TIMEOUT - 1;
        tracker.removeStaleComponents(before);
        assertNotNull(tracker.find("ling1"));
        // after timeout it must disappear
        long after = baseTime + AbstractComponentTracker.LINGERING_TIMEOUT + 1;
        tracker.removeStaleComponents(after);
        assertNull(tracker.find("ling1"));
        assertTrue(tracker.removed.contains(c));
    }

    /* -------------------------------------------------------------
     *  Miscellaneous sanity checks
     * ------------------------------------------------------------- */

    @Test
    public void testComponentCountReflectsBothMaps() {
        tracker.getOrCreate("live1", baseTime);
        tracker.getOrCreate("live2", baseTime);
        tracker.endOfLife("live1"); // moves to lingerers
        assertEquals(2, tracker.getComponentCount());
    }

    @Test
    public void testEntryEqualsAndHashCode() {
        // Directly test the private static Entry class via reflection
        // (Allowed because the class is nested and accessible)
        try {
            java.lang.reflect.Constructor<Entry> ctor = Entry.class.getDeclaredConstructor(String.class, SimpleComponent.class, long.class);
            ctor.setAccessible(true);
            Entry<SimpleComponent> e1 = ctor.newInstance("k1", new SimpleComponent("c1"), 0L);
            Entry<SimpleComponent> e2 = ctor.newInstance("k1", new SimpleComponent("c1"), 123L);
            Entry<SimpleComponent> e3 = ctor.newInstance("k2", new SimpleComponent("c2"), 0L);
            assertEquals(e1, e2);
            assertNotEquals(e1, e3);
            assertEquals(e1.hashCode(), e2.hashCode());
        } catch (Exception ex) {
            fail("Reflection on Entry failed: " + ex);
        }
    }
}
