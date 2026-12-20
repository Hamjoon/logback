package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class AbstractComponentTrackerTest {

    /**
     * Simple concrete implementation of AbstractComponentTracker for testing.
     * The component type is String.  The component value is “Component-” + key.
     * The tracker records components passed to {@code processPriorToRemoval}
     * in a list so that tests can assert removal behaviour.
     * Stale components are defined via a Set of keys supplied by the test.
     */
    private static class TestComponentTracker extends AbstractComponentTracker<String> {

        private final List<String> removedComponents = new ArrayList<>();
        private final Set<String> staleKeys = new HashSet<>();

        /** expose removed components for verification */
        List<String> getRemovedComponents() {
            return removedComponents;
        }

        /** mark a key as stale – the tracker will treat its component as stale */
        void markStale(String key) {
            staleKeys.add(key);
        }

        @Override
        protected void processPriorToRemoval(String component) {
            removedComponents.add(component);
        }

        @Override
        protected String buildComponent(String key) {
            return "Component-" + key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // a component is stale if its key (embedded in the value) is in the set
            if (c == null) return false;
            // value format is "Component-" + key
            String key = c.substring("Component-".length());
            return staleKeys.contains(key);
        }
    }

    private TestComponentTracker tracker;

    @Before
    public void setUp() {
        tracker = new TestComponentTracker();
    }

    // ----------------------------------------------------------------------
    //  List of public methods (signatures) extracted from AbstractComponentTracker
    // ----------------------------------------------------------------------
    // int getComponentCount()
    // synchronized C find(String key)
    // synchronized C getOrCreate(String key, long timestamp)
    // void endOfLife(String key)
    // synchronized void removeStaleComponents(long now)
    // Set<String> allKeys()
    // Collection<C> allComponents()
    // long getTimeout()
    // void setTimeout(long timeout)
    // int getMaxComponents()
    // void setMaxComponents(int maxComponents)

    // ----------------------------------------------------------------------
    //  Basic functionality tests
    // ----------------------------------------------------------------------

    @Test
    public void testGetComponentCountInitiallyZero() {
        assertEquals(0, tracker.getComponentCount());
    }

    @Test
    public void testGetOrCreateCreatesNewComponent() {
        long ts = System.currentTimeMillis();
        String comp = tracker.getOrCreate("key1", ts);
        assertEquals("Component-key1", comp);
        assertEquals(1, tracker.getComponentCount());
        // second call with same key should return same instance (same value)
        String comp2 = tracker.getOrCreate("key1", ts + 1000);
        assertSame(comp, comp2);
        assertEquals(1, tracker.getComponentCount());
    }

    @Test
    public void testFindReturnsComponentOrNull() {
        assertNull(tracker.find("missing"));
        long ts = System.currentTimeMillis();
        tracker.getOrCreate("present", ts);
        assertEquals("Component-present", tracker.find("present"));
    }

    @Test
    public void testEndOfLifeMovesComponentToLingerers() {
        long ts = System.currentTimeMillis();
        tracker.getOrCreate("toEnd", ts);
        assertTrue(tracker.allKeys().contains("toEnd"));
        tracker.endOfLife("toEnd");
        // after endOfLife the key must still be present (now in lingerers)
        assertTrue(tracker.allKeys().contains("toEnd"));
        // component should still be findable (searches both maps)
        assertEquals("Component-toEnd", tracker.find("toEnd"));
        // internal state: liveMap should not contain the key
        // we infer this by checking that endOfLife does not increase component count
        assertEquals(1, tracker.getComponentCount());
    }

    @Test
    public void testAllKeysAndAllComponentsAggregateBothMaps() {
        long now = System.currentTimeMillis();
        tracker.getOrCreate("live1", now);
        tracker.getOrCreate("live2", now);
        tracker.endOfLife("live1"); // move to lingerers
        Set<String> keys = tracker.allKeys();
        assertTrue(keys.contains("live1"));
        assertTrue(keys.contains("live2"));
        Collection<String> comps = tracker.allComponents();
        assertTrue(comps.contains("Component-live1"));
        assertTrue(comps.contains("Component-live2"));
    }

    @Test
    public void testTimeoutGetterSetter() {
        long old = tracker.getTimeout();
        tracker.setTimeout(12345L);
        assertEquals(12345L, tracker.getTimeout());
        // restore original value to avoid side‑effects on other tests
        tracker.setTimeout(old);
    }

    @Test
    public void testMaxComponentsGetterSetter() {
        int old = tracker.getMaxComponents();
        tracker.setMaxComponents(7);
        assertEquals(7, tracker.getMaxComponents());
        tracker.setMaxComponents(old);
    }

    // ----------------------------------------------------------------------
    //  Edge‑case and exception handling tests
    // ----------------------------------------------------------------------

    @Test
    public void testGetOrCreateUpdatesTimestampWhenComponentExists() {
        long ts1 = 1000L;
        long ts2 = 2000L;
        tracker.getOrCreate("key", ts1);
        // second call should only update the timestamp (no new component)
        tracker.getOrCreate("key", ts2);
        // force removal by setting a tiny timeout and a now that exceeds ts2 + timeout
        tracker.setTimeout(0);
        tracker.removeStaleComponents(ts2 + 1);
        // component should have been removed because its timestamp was updated to ts2
        assertNull(tracker.find("key"));
    }

    @Test
    public void testRemoveStaleComponentsRespectsWaitBetweenIterations() {
        long now = System.currentTimeMillis();
        tracker.setTimeout(0); // make component immediately stale
        tracker.getOrCreate("stale", now - 1000);
        // first removal should happen
        tracker.removeStaleComponents(now);
        assertEquals(0, tracker.getComponentCount());
        // add another component
        tracker.getOrCreate("stillStale", now - 1000);
        // second call too soon – should NOT remove
        tracker.removeStaleComponents(now + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS / 2);
        assertEquals(1, tracker.getComponentCount());
        // after waiting enough time, removal occurs
        tracker.removeStaleComponents(now + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1);
        assertEquals(0, tracker.getComponentCount());
    }

    @Test
    public void testRemoveStaleComponentsRemovesStaleByComponentFlag() {
        long now = System.currentTimeMillis();
        tracker.setTimeout(Long.MAX_VALUE); // normal timeout will not fire
        tracker.getOrCreate("flagged", now);
        tracker.markStale("flagged");
        tracker.removeStaleComponents(now + 1);
        assertEquals(0, tracker.getComponentCount());
        assertTrue(tracker.getRemovedComponents().contains("Component-flagged"));
    }

    @Test
    public void testLingerersAreRemovedAfterLingeringTimeout() {
        long now = System.currentTimeMillis();
        tracker.getOrCreate("ling", now);
        tracker.endOfLife("ling"); // move to lingerers
        // fast‑forward beyond lingering timeout
        long later = now + AbstractComponentTracker.LINGERING_TIMEOUT + 1;
        tracker.removeStaleComponents(later);
        assertEquals(0, tracker.getComponentCount());
        assertTrue(tracker.getRemovedComponents().contains("Component-ling"));
    }

    @Test
    public void testExcedentComponentRemovalRespectsMaxComponents() {
        // set a low maxComponents limit
        tracker.setMaxComponents(2);
        long now = System.currentTimeMillis();
        tracker.getOrCreate("c1", now);
        tracker.getOrCreate("c2", now);
        tracker.getOrCreate("c3", now);
        // ensure all three are present before removal
        assertEquals(3, tracker.getComponentCount());
        // invoke removal (wait interval satisfied)
        tracker.removeStaleComponents(now + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1);
        // only two should survive; the eldest (c1) should have been removed
        assertEquals(2, tracker.getComponentCount());
        assertNull(tracker.find("c1"));
        assertNotNull(tracker.find("c2"));
        assertNotNull(tracker.find("c3"));
        // verify that the removed component was processed
        assertTrue(tracker.getRemovedComponents().contains("Component-c1"));
    }

    @Test
    public void testNullKeyBehaviour() {
        // LinkedHashMap permits a null key; the tracker should handle it gracefully
        long ts = System.currentTimeMillis();
        String comp = tracker.getOrCreate(null, ts);
        assertEquals("Component-null", comp);
        assertEquals(comp, tracker.find(null));
        tracker.endOfLife(null);
        // after moving to lingerers, component should still be findable
        assertEquals(comp, tracker.find(null));
        // finally remove it via timeout
        tracker.setTimeout(0);
        tracker.removeStaleComponents(ts + 1);
        assertNull(tracker.find(null));
    }

    // ----------------------------------------------------------------------
    //  Additional sanity checks for internal helper methods indirectly
    // ----------------------------------------------------------------------

    @Test
    public void testSetAndGetTimeoutAffectsStaleness() {
        long now = System.currentTimeMillis();
        tracker.setTimeout(5000L); // 5 seconds
        tracker.getOrCreate("temp", now);
        // still fresh
        tracker.removeStaleComponents(now + 4000);
        assertEquals(1, tracker.getComponentCount());
        // become stale after timeout
        tracker.removeStaleComponents(now + 6000);
        assertEquals(0, tracker.getComponentCount());
    }

    @Test
    public void testAllComponentsReflectsBothMapsAfterRemoval() {
        long now = System.currentTimeMillis();
        tracker.getOrCreate("a", now);
        tracker.getOrCreate("b", now);
        tracker.endOfLife("a");
        // before removal
        Collection<String> comps = tracker.allComponents();
        assertTrue(comps.contains("Component-a"));
        assertTrue(comps.contains("Component-b"));
        // fast‑forward past lingering timeout and remove
        tracker.removeStaleComponents(now + AbstractComponentTracker.LINGERING_TIMEOUT + 10);
        comps = tracker.allComponents();
        assertTrue(comps.isEmpty());
    }
}
