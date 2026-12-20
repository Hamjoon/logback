package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class CyclicBufferTrackerTest {

    @Test
    public void testDefaultAndCustomBufferSize() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        // default size
        assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, tracker.getBufferSize());

        // create a buffer with default size
        CyclicBuffer<String> defaultBuf = tracker.getOrCreate("default", System.currentTimeMillis());
        assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, defaultBuf.getMaxSize());

        // change the size and create another buffer
        int newSize = 42;
        tracker.setBufferSize(newSize);
        assertEquals(newSize, tracker.getBufferSize());

        CyclicBuffer<String> customBuf = tracker.getOrCreate("custom", System.currentTimeMillis());
        assertEquals(newSize, customBuf.getMaxSize());
    }

    @Test
    public void testGetOrCreateReturnsSameInstanceAndComponentCount() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        CyclicBuffer<String> first = tracker.getOrCreate("key", System.currentTimeMillis());
        assertNotNull(first);
        assertEquals(1, tracker.getComponentCount());

        // second call with same key must return the same instance
        CyclicBuffer<String> second = tracker.getOrCreate("key", System.currentTimeMillis() + 10);
        assertSame(first, second);
        assertEquals(1, tracker.getComponentCount());

        // a different key creates a new component
        CyclicBuffer<String> third = tracker.getOrCreate("other", System.currentTimeMillis() + 20);
        assertNotSame(first, third);
        assertEquals(2, tracker.getComponentCount());
    }

    @Test
    public void testLiveAndLingererKeyLists() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        tracker.getOrCreate("first", System.currentTimeMillis());
        tracker.getOrCreate("second", System.currentTimeMillis());

        List<String> live = tracker.liveKeysAsOrderedList();
        assertEquals(2, live.size());
        assertEquals("first", live.get(0));
        assertEquals("second", live.get(1));

        // move "first" to lingerers
        tracker.endOfLife("first");

        List<String> liveAfter = tracker.liveKeysAsOrderedList();
        List<String> lingerers = tracker.lingererKeysAsOrderedList();

        assertEquals(1, liveAfter.size());
        assertEquals("second", liveAfter.get(0));

        assertEquals(1, lingerers.size());
        assertEquals("first", lingerers.get(0));
    }

    @Test
    public void testRemovalClearsBufferAndPurgesLingerer() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        // use a tiny timeout to make removal deterministic
        tracker.setTimeout(0L);

        CyclicBuffer<String> buf = tracker.getOrCreate("toRemove", System.currentTimeMillis());
        buf.add("event1");
        buf.add("event2");
        assertEquals(2, buf.length());

        // mark it as end‑of‑life
        tracker.endOfLife("toRemove");
        assertTrue(tracker.lingererKeysAsOrderedList().contains("toRemove"));

        // invoke removal with a timestamp that is after the timeout
        long now = System.currentTimeMillis() + 1000;
        tracker.removeStaleComponents(now);

        // after removal the lingerer list should be empty
        assertFalse(tracker.lingererKeysAsOrderedList().contains("toRemove"));
        // component count must have decreased
        assertEquals(0, tracker.getComponentCount());
        // the buffer must have been cleared by processPriorToRemoval()
        assertEquals(0, buf.length());
    }

    @Test
    public void testMaxComponentsEnforcement() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        // limit the tracker to 2 live components
        tracker.setMaxComponents(2);

        tracker.getOrCreate("one", System.currentTimeMillis());
        tracker.getOrCreate("two", System.currentTimeMillis());

        // at this point we have exactly the max number of components
        assertEquals(2, tracker.getComponentCount());
        List<String> liveBefore = tracker.liveKeysAsOrderedList();
        assertTrue(liveBefore.contains("one"));
        assertTrue(liveBefore.contains("two"));

        // adding a third component should evict the oldest ("one")
        tracker.getOrCreate("three", System.currentTimeMillis());

        // component count must still be 2
        assertEquals(2, tracker.getComponentCount());

        List<String> liveAfter = tracker.liveKeysAsOrderedList();
        assertFalse(liveAfter.contains("one"));
        assertTrue(liveAfter.contains("two"));
        assertTrue(liveAfter.contains("three"));

        // the evicted buffer must have been cleared
        // we can retrieve it via find (it should be null because it was removed)
        assertNull(tracker.find("one"));
    }

    @Test
    public void testAllKeysAndAllComponentsReflectState() {
        CyclicBufferTracker<Integer> tracker = new CyclicBufferTracker<>();

        tracker.getOrCreate("a", System.currentTimeMillis());
        tracker.getOrCreate("b", System.currentTimeMillis());

        Set<String> allKeys = tracker.allKeys();
        assertEquals(2, allKeys.size());
        assertTrue(allKeys.contains("a"));
        assertTrue(allKeys.contains("b"));

        // end of life for one key
        tracker.endOfLife("a");
        Set<String> keysAfterEol = tracker.allKeys();
        // both live and lingerer keys are part of the global key set
        assertTrue(keysAfterEol.contains("a"));
        assertTrue(keysAfterEol.contains("b"));

        // remove stale components after timeout
        tracker.setTimeout(0L);
        tracker.removeStaleComponents(System.currentTimeMillis() + 100);

        // now only the still‑live key should remain
        Set<String> finalKeys = tracker.allKeys();
        assertEquals(1, finalKeys.size());
        assertTrue(finalKeys.contains("b"));

        // component collection must match component count
        assertEquals(tracker.getComponentCount(), tracker.allComponents().size());
    }

    @Test
    public void testFindReturnsNullForUnknownKey() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        assertNull(tracker.find("nonexistent"));
    }

    @Test
    public void testComponentStalenessNeverTriggersRemoval() {
        // isComponentStale always returns false, therefore removal is driven only by timeout.
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setTimeout(Long.MAX_VALUE); // effectively disable timeout‑based removal

        tracker.getOrCreate("stable", System.currentTimeMillis());
        tracker.endOfLife("stable");

        // invoke removal with a very large now value; stale check is false, so the component should stay
        tracker.removeStaleComponents(System.currentTimeMillis() + 1_000_000L);

        // the lingerer should still be present because it was not considered stale
        assertTrue(tracker.lingererKeysAsOrderedList().contains("stable"));
        assertEquals(1, tracker.getComponentCount());
    }
}
