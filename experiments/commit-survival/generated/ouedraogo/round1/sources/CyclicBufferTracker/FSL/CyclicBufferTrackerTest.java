package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class CyclicBufferTrackerTest {

    /**
     * Verify the default configuration of a freshly created tracker.
     */
    @Test
    public void testDefaults() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        // default buffer size
        assertEquals(256, tracker.getBufferSize());

        // default max number of buffers (inherited from AbstractComponentTracker)
        assertEquals(CyclicBufferTracker.DEFAULT_NUMBER_OF_BUFFERS, tracker.getMaxComponents());

        // there are no components yet
        assertEquals(0, tracker.getComponentCount());
        assertTrue(tracker.allKeys().isEmpty());
    }

    /**
     * Verify that the buffer size can be changed before a component is created
     * and that the created CyclicBuffer respects that size.
     */
    @Test
    public void testBufferSizeConfiguration() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        tracker.setBufferSize(10);
        assertEquals(10, tracker.getBufferSize());

        // create a component – it must be built with the new size
        CyclicBuffer<String> buffer = tracker.getOrCreate("buf1", System.currentTimeMillis());
        assertNotNull(buffer);
        assertEquals(10, buffer.getMaxSize());

        // fill the buffer to its capacity and verify that further adds overwrite the oldest entry
        for (int i = 0; i < 12; i++) {
            buffer.add("msg-" + i);
        }
        // after 12 adds the buffer should still contain exactly 10 elements
        assertEquals(10, buffer.length());

        // the most recent element should be the last one added
        assertEquals("msg-11", buffer.get());
    }

    /**
     * Verify that getOrCreate returns the same instance for the same key
     * and that the live‑keys list reflects the current state.
     */
    @Test
    public void testGetOrCreateIdempotent() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        CyclicBuffer<String> first = tracker.getOrCreate("alpha", System.currentTimeMillis());
        CyclicBuffer<String> second = tracker.getOrCreate("alpha", System.currentTimeMillis());

        // the same instance must be returned
        assertSame(first, second);
        assertEquals(1, tracker.getComponentCount());

        List<String> live = tracker.liveKeysAsOrderedList();
        assertEquals(1, live.size());
        assertEquals("alpha", live.get(0));

        // unknown key returns null from find()
        assertNull(tracker.find("unknown"));
    }

    /**
     * Verify the transition from live to lingerer state via endOfLife,
     * and that the component is cleared only after removal processing.
     */
    @Test
    public void testEndOfLifeAndRemoval() throws InterruptedException {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        // use a tiny timeout so we can force removal immediately
        tracker.setTimeout(0L);

        // create component and add a payload
        CyclicBuffer<String> buffer = tracker.getOrCreate("beta", System.currentTimeMillis());
        buffer.add("payload");
        assertEquals(1, buffer.length());

        // move the component to the lingerers map
        tracker.endOfLife("beta");

        // after endOfLife it must no longer be live, but must be a lingerer
        assertTrue(tracker.liveKeysAsOrderedList().isEmpty());
        List<String> lingerers = tracker.lingererKeysAsOrderedList();
        assertEquals(1, lingerers.size());
        assertEquals("beta", lingerers.get(0));

        // the buffer must still contain the payload at this point
        assertEquals(1, buffer.length());
        assertEquals("payload", buffer.get());

        // invoke removal – because timeout == 0 the component is considered stale
        tracker.removeStaleComponents(System.currentTimeMillis());

        // processPriorToRemoval clears the buffer
        assertEquals(0, buffer.length());

        // component must have been removed from both maps
        assertTrue(tracker.liveKeysAsOrderedList().isEmpty());
        assertTrue(tracker.lingererKeysAsOrderedList().isEmpty());
        assertEquals(0, tracker.getComponentCount());
    }

    /**
     * Verify that calling endOfLife on a non‑existent key does not affect internal state.
     */
    @Test
    public void testEndOfLifeUnknownKey() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        // no components yet
        assertEquals(0, tracker.getComponentCount());

        // endOfLife on a key that was never created should be a no‑op
        tracker.endOfLife("ghost");

        // state must remain unchanged
        assertEquals(0, tracker.getComponentCount());
        assertTrue(tracker.liveKeysAsOrderedList().isEmpty());
        assertTrue(tracker.lingererKeysAsOrderedList().isEmpty());
    }

    /**
     * Verify that removeStaleComponents does nothing when there are no lingerers.
     */
    @Test
    public void testRemoveStaleComponentsWhenEmpty() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        // populate a live component – it should stay live because we never call endOfLife
        tracker.getOrCreate("live", System.currentTimeMillis());

        // ensure there are no lingerers
        assertTrue(tracker.lingererKeysAsOrderedList().isEmpty());

        // invoke removal – should leave the live component untouched
        tracker.removeStaleComponents(System.currentTimeMillis());

        assertEquals(1, tracker.getComponentCount());
        assertEquals(1, tracker.liveKeysAsOrderedList().size());
        assertTrue(tracker.lingererKeysAsOrderedList().isEmpty());
    }

    /**
     * Verify that allKeys() and allComponents() reflect both live and lingerer entries.
     */
    @Test
    public void testAllKeysAndAllComponents() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        // create two components
        CyclicBuffer<String> a = tracker.getOrCreate("A", System.currentTimeMillis());
        CyclicBuffer<String> b = tracker.getOrCreate("B", System.currentTimeMillis());

        // move one to lingerers
        tracker.endOfLife("A");

        Set<String> keys = tracker.allKeys();
        assertEquals(2, keys.size());
        assertTrue(keys.contains("A"));
        assertTrue(keys.contains("B"));

        // allComponents should contain both buffers
        assertEquals(2, tracker.allComponents().size());
        assertTrue(tracker.allComponents().contains(a));
        assertTrue(tracker.allComponents().contains(b));
    }
}
