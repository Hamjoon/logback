package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class CyclicBufferTrackerTest {

    /* ----------------------------------------------------------------------
     *  Helper methods to create a tracker with known state
     * ---------------------------------------------------------------------- */
    private CyclicBufferTracker<String> createTracker() {
        return new CyclicBufferTracker<>();
    }

    private void addEntry(CyclicBufferTracker<String> tracker, String key, String value) {
        CyclicBuffer<String> buf = tracker.getOrCreate(key, System.currentTimeMillis());
        buf.add(value);
    }

    /* ----------------------------------------------------------------------
     *  1. Constructor & default configuration
     * ---------------------------------------------------------------------- */
    @Test
    public void testDefaultConstruction() {
        CyclicBufferTracker<String> tracker = createTracker();

        // default max components = DEFAULT_NUMBER_OF_BUFFERS (64)
        assertEquals(CyclicBufferTracker.DEFAULT_NUMBER_OF_BUFFERS, tracker.getMaxComponents());

        // default buffer size = DEFAULT_BUFFER_SIZE (256)
        assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, tracker.getBufferSize());

        // no components initially
        assertEquals(0, tracker.getComponentCount());
        assertTrue(tracker.allKeys().isEmpty());
    }

    /* ----------------------------------------------------------------------
     *  2. getBufferSize / setBufferSize
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetSetBufferSize() {
        CyclicBufferTracker<String> tracker = createTracker();

        // change buffer size and verify getter
        tracker.setBufferSize(128);
        assertEquals(128, tracker.getBufferSize());

        // new component must respect the new size
        CyclicBuffer<String> buf = tracker.getOrCreate("key1", System.currentTimeMillis());
        assertEquals(128, buf.getMaxSize());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetNegativeBufferSizeThrowsWhenCreatingComponent() {
        CyclicBufferTracker<String> tracker = createTracker();
        tracker.setBufferSize(-10);               // set illegal size
        // the following call triggers buildComponent which should throw
        tracker.getOrCreate("badKey", System.currentTimeMillis());
    }

    /* ----------------------------------------------------------------------
     *  3. liveKeysAsOrderedList & lingererKeysAsOrderedList
     * ---------------------------------------------------------------------- */
    @Test
    public void testLiveAndLingererKeyOrdering() {
        CyclicBufferTracker<String> tracker = createTracker();

        // create three components in order
        tracker.getOrCreate("first", System.currentTimeMillis());
        tracker.getOrCreate("second", System.currentTimeMillis());
        tracker.getOrCreate("third", System.currentTimeMillis());

        List<String> live = tracker.liveKeysAsOrderedList();
        assertEquals(3, live.size());
        assertEquals("first", live.get(0));
        assertEquals("second", live.get(1));
        assertEquals("third", live.get(2));

        // move "second" to end‑of‑life
        tracker.endOfLife("second");

        // now live keys should not contain "second"
        live = tracker.liveKeysAsOrderedList();
        assertEquals(2, live.size());
        assertFalse(live.contains("second"));
        assertEquals("first", live.get(0));
        assertEquals("third", live.get(1));

        // lingerer list should contain "second" as the only entry
        List<String> linger = tracker.lingererKeysAsOrderedList();
        assertEquals(1, linger.size());
        assertEquals("second", linger.get(0));
    }

    /* ----------------------------------------------------------------------
     *  4. isComponentStale – always false, therefore removeStaleComponents
     *     should never remove live components.
     * ---------------------------------------------------------------------- */
    @Test
    public void testRemoveStaleComponentsDoesNotRemoveWhenStaleIsAlwaysFalse() {
        CyclicBufferTracker<String> tracker = createTracker();

        tracker.getOrCreate("alpha", System.currentTimeMillis());
        tracker.getOrCreate("beta", System.currentTimeMillis());

        assertEquals(2, tracker.getComponentCount());

        // invoke removal with a far‑future timestamp
        tracker.removeStaleComponents(System.currentTimeMillis() + 10_000L);

        // count must stay the same because isComponentStale is hard‑coded to false
        assertEquals(2, tracker.getComponentCount());
        assertTrue(tracker.liveKeysAsOrderedList().contains("alpha"));
        assertTrue(tracker.liveKeysAsOrderedList().contains("beta"));
    }

    /* ----------------------------------------------------------------------
     *  5. Max components limit – oldest live component should be evicted
     * ---------------------------------------------------------------------- */
    @Test
    public void testMaxComponentsEviction() {
        CyclicBufferTracker<String> tracker = createTracker();

        // set a small max to make eviction deterministic
        tracker.setMaxComponents(3);

        // add four distinct components
        tracker.getOrCreate("c1", System.currentTimeMillis());
        tracker.getOrCreate("c2", System.currentTimeMillis());
        tracker.getOrCreate("c3", System.currentTimeMillis());

        // at this point we have exactly the limit
        assertEquals(3, tracker.getComponentCount());
        assertTrue(tracker.liveKeysAsOrderedList().contains("c1"));
        assertTrue(tracker.liveKeysAsOrderedList().contains("c2"));
        assertTrue(tracker.liveKeysAsOrderedList().contains("c3"));

        // adding a fourth component forces eviction of the oldest (c1)
        tracker.getOrCreate("c4", System.currentTimeMillis());

        // c1 should have been removed; its buffer must be cleared
        assertEquals(3, tracker.getComponentCount());
        assertFalse(tracker.liveKeysAsOrderedList().contains("c1"));
        assertTrue(tracker.liveKeysAsOrderedList().contains("c4"));

        // Verify that the cleared buffer for "c1" is indeed empty
        // (we retrieve the old buffer via the lingerer map – it is stored there after eviction)
        List<String> linger = tracker.lingererKeysAsOrderedList();
        assertTrue(linger.contains("c1"));
        CyclicBuffer<String> clearedBuf = tracker.find("c1");
        // find returns null for evicted keys, but we can still assert that the internal map no longer holds data
        assertNull(clearedBuf);
    }

    /* ----------------------------------------------------------------------
     *  6. ProcessPriorToRemoval – buffer should be cleared when component is evicted
     * ---------------------------------------------------------------------- */
    @Test
    public void testProcessPriorToRemovalClearsBuffer() {
        CyclicBufferTracker<String> tracker = createTracker();
        tracker.setMaxComponents(1);

        // first component, add an entry
        CyclicBuffer<String> first = tracker.getOrCreate("first", System.currentTimeMillis());
        first.add("payload");

        assertEquals(1, first.length());

        // adding second component triggers eviction of the first
        tracker.getOrCreate("second", System.currentTimeMillis());

        // after eviction, the original buffer must be cleared
        assertEquals(0, first.length());
    }

    /* ----------------------------------------------------------------------
     *  7. Timeout handling – ensure that setting timeout does not affect removal
     *     because isComponentStale always returns false.
     * ---------------------------------------------------------------------- */
    @Test
    public void testTimeoutDoesNotCauseRemovalWhenStaleIsFalse() {
        CyclicBufferTracker<String> tracker = createTracker();

        tracker.setTimeout(1L); // 1 millisecond timeout (arbitrary)

        tracker.getOrCreate("tKey", System.currentTimeMillis());

        // wait a bit to exceed the timeout
        try {
            Thread.sleep(5);
        } catch (InterruptedException ignored) { }

        // invoke removal with current time
        tracker.removeStaleComponents(System.currentTimeMillis());

        // component must still be present
        assertEquals(1, tracker.getComponentCount());
        assertTrue(tracker.liveKeysAsOrderedList().contains("tKey"));
    }

    /* ----------------------------------------------------------------------
     *  8. Basic sanity check for buildComponent – it respects current bufferSize
     * ---------------------------------------------------------------------- */
    @Test
    public void testBuildComponentRespectsCurrentBufferSize() {
        CyclicBufferTracker<String> tracker = createTracker();

        tracker.setBufferSize(42);
        CyclicBuffer<String> buf = tracker.getOrCreate("buildTest", System.currentTimeMillis());

        assertEquals(42, buf.getMaxSize());
    }

    /* ----------------------------------------------------------------------
     *  9. Verify that find returns the same instance that was created
     * ---------------------------------------------------------------------- */
    @Test
    public void testFindReturnsExistingComponent() {
        CyclicBufferTracker<String> tracker = createTracker();

        CyclicBuffer<String> created = tracker.getOrCreate("findKey", System.currentTimeMillis());
        CyclicBuffer<String> found = tracker.find("findKey");

        assertSame(created, found);
    }

    /* ----------------------------------------------------------------------
     *  10. allComponents and allKeys reflect current live + lingerer state
     * ---------------------------------------------------------------------- */
    @Test
    public void testAllComponentsAndAllKeys() {
        CyclicBufferTracker<String> tracker = createTracker();

        tracker.getOrCreate("a", System.currentTimeMillis());
        tracker.getOrCreate("b", System.currentTimeMillis());
        tracker.endOfLife("a"); // move "a" to lingerer

        // allKeys should contain both "a" and "b"
        assertTrue(tracker.allKeys().contains("a"));
        assertTrue(tracker.allKeys().contains("b"));
        assertEquals(2, tracker.allKeys().size());

        // allComponents should contain exactly two buffers (live + lingerer)
        assertEquals(2, tracker.allComponents().size());
    }
}
