package ch.qos.logback.core.spi;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.Collection;
import java.util.Set;

import static org.junit.Assert.*;

public class AbstractComponentTrackerTest {

    /**
     * Simple concrete implementation of {@link AbstractComponentTracker} that works with {@link String}
     * components.  It records every component passed to {@code processPriorToRemoval} so that the test
     * can verify that removal really happened.
     */
    private static class StringComponentTracker extends AbstractComponentTracker<String> {

        // a list that remembers the components that have been removed
        private final java.util.List<String> removed = new java.util.ArrayList<>();

        @Override
        protected void processPriorToRemoval(String component) {
            removed.add(component);
        }

        @Override
        protected String buildComponent(String key) {
            // the component is simply the key prefixed with "comp-"
            return "comp-" + key;
        }

        @Override
        protected boolean isComponentStale(String c) {
            // make a component stale only if it contains the word "stale"
            return c != null && c.contains("stale");
        }

        /** Helper to query which components have been removed. */
        java.util.List<String> getRemovedComponents() {
            return removed;
        }
    }

    /** -------------------------------------------------------------------------
     *  1.  List of public methods (including inherited ones) in AbstractComponentTracker
     * -------------------------------------------------------------------------- */
    // public int getComponentCount()
    // public synchronized String find(String key)
    // public synchronized String getOrCreate(String key, long timestamp)
    // public void endOfLife(String key)
    // public synchronized void removeStaleComponents(long now)
    // public Set<String> allKeys()
    // public Collection<String> allComponents()
    // public long getTimeout()
    // public void setTimeout(long timeout)
    // public int getMaxComponents()
    // public void setMaxComponents(int maxComponents)

    /** -------------------------------------------------------------------------
     *  2.  Basic functionality tests
     * -------------------------------------------------------------------------- */

    @Test
    public void testGetComponentCount_initiallyZero() {
        StringComponentTracker tracker = new StringComponentTracker();
        assertEquals(0, tracker.getComponentCount());
    }

    @Test
    public void testGetOrCreate_andFind() {
        StringComponentTracker tracker = new StringComponentTracker();
        long ts = System.currentTimeMillis();
        String comp = tracker.getOrCreate("A", ts);
        assertEquals("comp-A", comp);
        assertEquals(1, tracker.getComponentCount());

        // find should return the same instance
        String found = tracker.find("A");
        assertEquals(comp, found);
    }

    @Test
    public void testFind_nonExistingKeyReturnsNull() {
        StringComponentTracker tracker = new StringComponentTracker();
        assertNull(tracker.find("nonexistent"));
    }

    @Test
    public void testEndOfLife_movesComponentToLingerers() {
        StringComponentTracker tracker = new StringComponentTracker();
        long ts = System.currentTimeMillis();
        tracker.getOrCreate("B", ts);
        assertTrue(tracker.allKeys().contains("B"));
        assertEquals(1, tracker.getComponentCount());

        tracker.endOfLife("B");
        // after endOfLife the key is still present (now in lingerers)
        assertTrue(tracker.allKeys().contains("B"));
        assertEquals(1, tracker.getComponentCount());
    }

    @Test
    public void testAllKeys_andAllComponents() {
        StringComponentTracker tracker = new StringComponentTracker();
        tracker.getOrCreate("K1", System.currentTimeMillis());
        tracker.getOrCreate("K2", System.currentTimeMillis());
        tracker.endOfLife("K1"); // move K1 to lingerers

        Set<String> keys = tracker.allKeys();
        assertTrue(keys.contains("K1"));
        assertTrue(keys.contains("K2"));
        assertEquals(2, keys.size());

        Collection<String> comps = tracker.allComponents();
        assertTrue(comps.contains("comp-K1"));
        assertTrue(comps.contains("comp-K2"));
        assertEquals(2, comps.size());
    }

    @Test
    public void testTimeoutGetterSetter() {
        StringComponentTracker tracker = new StringComponentTracker();
        long original = tracker.getTimeout();
        tracker.setTimeout(12345L);
        assertEquals(12345L, tracker.getTimeout());
        // restore original to avoid side‑effects on other tests
        tracker.setTimeout(original);
    }

    @Test
    public void testMaxComponentsGetterSetter() {
        StringComponentTracker tracker = new StringComponentTracker();
        int original = tracker.getMaxComponents();
        tracker.setMaxComponents(77);
        assertEquals(77, tracker.getMaxComponents());
        // restore original value
        tracker.setMaxComponents(original);
    }

    /** -------------------------------------------------------------------------
     *  3.  Edge‑case & exception handling tests
     * -------------------------------------------------------------------------- */

    @Test
    public void testRemoveStaleComponents_tooSoonDoesNothing() {
        StringComponentTracker tracker = new StringComponentTracker();
        long now = System.currentTimeMillis();
        tracker.getOrCreate("X", now);
        // first removal – should happen
        tracker.removeStaleComponents(now + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1);
        assertEquals(1, tracker.getComponentCount());

        // call again immediately – should be ignored
        tracker.removeStaleComponents(now + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 2);
        // component still present
        assertEquals(1, tracker.getComponentCount());
    }

    @Test
    public void testRemoveStaleComponents_byMaxComponents() {
        StringComponentTracker tracker = new StringComponentTracker();
        tracker.setMaxComponents(2);
        long base = System.currentTimeMillis();

        tracker.getOrCreate("A", base);
        tracker.getOrCreate("B", base);
        tracker.getOrCreate("C", base); // now size = 3 > maxComponents

        // ensure enough time has passed for removal iteration
        long now = base + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(now);

        // The oldest entry (A) must have been removed
        assertNull(tracker.find("A"));
        assertEquals(2, tracker.getComponentCount());
        // verify that processPriorToRemoval was invoked for the removed component
        assertTrue(tracker.getRemovedComponents().contains("comp-A"));
    }

    @Test
    public void testRemoveStaleComponents_byTimeout() {
        StringComponentTracker tracker = new StringComponentTracker();
        // make timeout very short
        tracker.setTimeout(10L);
        long now = System.currentTimeMillis();

        // component created in the past (20 ms ago) → should be stale
        tracker.getOrCreate("old", now - 20L);
        // component created now → not stale
        tracker.getOrCreate("new", now);

        long later = now + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(later);

        assertNull(tracker.find("old"));
        assertNotNull(tracker.find("new"));
        assertEquals(1, tracker.getComponentCount());
        assertTrue(tracker.getRemovedComponents().contains("comp-old"));
    }

    @Test
    public void testRemoveStaleComponents_byLingerTimeout() {
        StringComponentTracker tracker = new StringComponentTracker();
        long now = System.currentTimeMillis();

        tracker.getOrCreate("L", now);
        tracker.endOfLife("L"); // moves to lingerers with timestamp = now

        // fast‑forward beyond LINGERING_TIMEOUT (10 seconds)
        long later = now + AbstractComponentTracker.LINGERING_TIMEOUT + 1;
        // also ensure removal iteration is allowed
        later += AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;

        tracker.removeStaleComponents(later);

        // component should be gone from both maps
        assertNull(tracker.find("L"));
        assertEquals(0, tracker.getComponentCount());
        assertTrue(tracker.getRemovedComponents().contains("comp-L"));
    }

    @Test
    public void testRemoveStaleComponents_byComponentStaleFlag() {
        StringComponentTracker tracker = new StringComponentTracker();
        long now = System.currentTimeMillis();

        // component that contains the word "stale" will be reported as stale by isComponentStale()
        tracker.getOrCreate("staleKey", now);
        // a normal component
        tracker.getOrCreate("normalKey", now);

        long later = now + AbstractComponentTracker.WAIT_BETWEEN_SUCCESSIVE_REMOVAL_ITERATIONS + 1;
        tracker.removeStaleComponents(later);

        assertNull(tracker.find("staleKey"));
        assertNotNull(tracker.find("normalKey"));
        assertEquals(1, tracker.getComponentCount());
        assertTrue(tracker.getRemovedComponents().contains("comp-staleKey"));
    }

    @Test
    public void testGetOrCreate_updatesTimestamp() throws Exception {
        StringComponentTracker tracker = new StringComponentTracker();
        long ts1 = System.currentTimeMillis();
        tracker.getOrCreate("U", ts1);
        // capture internal Entry via reflection to inspect timestamp
        java.lang.reflect.Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        liveMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        LinkedHashMap<String, AbstractComponentTracker.Entry<String>> liveMap =
                (LinkedHashMap<String, AbstractComponentTracker.Entry<String>>) liveMapField.get(tracker);
        AbstractComponentTracker.Entry<String> entry = liveMap.get("U");
        assertNotNull(entry);
        assertEquals(ts1, entry.timestamp);

        // call getOrCreate again with a newer timestamp
        long ts2 = ts1 + 5000L;
        tracker.getOrCreate("U", ts2);
        assertEquals(ts2, entry.timestamp);
    }

    @Test
    public void testEndOfLife_onNonExistingKeyDoesNothing() {
        StringComponentTracker tracker = new StringComponentTracker();
        // no exception should be thrown
        tracker.endOfLife("doesNotExist");
        // internal maps remain empty
        assertEquals(0, tracker.getComponentCount());
    }

    @Test
    public void testAllKeysAndAllComponentsAfterVariousOperations() {
        StringComponentTracker tracker = new StringComponentTracker();
        long now = System.currentTimeMillis();
        tracker.getOrCreate("k1", now);
        tracker.getOrCreate("k2", now);
        tracker.endOfLife("k1"); // k1 moves to lingerers

        Set<String> keys = tracker.allKeys();
        assertTrue(keys.contains("k1"));
        assertTrue(keys.contains("k2"));
        assertEquals(2, keys.size());

        Collection<String> comps = tracker.allComponents();
        assertTrue(comps.contains("comp-k1"));
        assertTrue(comps.contains("comp-k2"));
        assertEquals(2, comps.size());
    }

    /** -------------------------------------------------------------------------
     *  4.  Helper methods (none needed – tests are self‑contained)
     * -------------------------------------------------------------------------- */
}
