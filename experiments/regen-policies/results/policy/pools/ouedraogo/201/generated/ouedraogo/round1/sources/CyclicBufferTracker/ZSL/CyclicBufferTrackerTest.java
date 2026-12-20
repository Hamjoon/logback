package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class CyclicBufferTrackerTest {

    @Test
    public void testDefaultConstructorAndDefaults() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        // default buffer size
        assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, tracker.getBufferSize());
        // default max components
        assertEquals(CyclicBufferTracker.DEFAULT_NUMBER_OF_BUFFERS, tracker.getMaxComponents());
        // default timeout (inherited from AbstractComponentTracker)
        assertTrue(tracker.getTimeout() > 0);
    }

    @Test
    public void testSetAndGetBufferSize() {
        CyclicBufferTracker<Integer> tracker = new CyclicBufferTracker<>();
        int customSize = 42;
        tracker.setBufferSize(customSize);
        assertEquals(customSize, tracker.getBufferSize());

        // the size should be applied to newly created buffers
        CyclicBuffer<Integer> buffer = tracker.getOrCreate("key1", System.currentTimeMillis());
        assertEquals(customSize, buffer.getMaxSize());

        // existing buffers stay unchanged
        buffer.add(1);
        assertEquals(1, buffer.length());
        tracker.setBufferSize(99);
        // the original buffer still has the old max size
        assertEquals(customSize, buffer.getMaxSize());
    }

    @Test
    public void testLiveAndLingererTrackingWhenMaxExceeded() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setMaxComponents(2); // force small limit
        long base = System.currentTimeMillis();

        tracker.getOrCreate("first", base);
        tracker.getOrCreate("second", base + 10);
        // still within limit – no lingerers yet
        assertEquals(2, tracker.liveKeysAsOrderedList().size());
        assertTrue(tracker.lingererKeysAsOrderedList().isEmpty());

        // adding third forces eviction of the oldest ("first")
        tracker.getOrCreate("third", base + 20);
        List<String> live = tracker.liveKeysAsOrderedList();
        List<String> linger = tracker.lingererKeysAsOrderedList();

        assertEquals(2, live.size());
        assertTrue(live.contains("second"));
        assertTrue(live.contains("third"));
        assertEquals(1, linger.size());
        assertEquals("first", linger.get(0));
    }

    @Test
    public void testEndOfLifeMovesComponentToLingerers() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setMaxComponents(5);
        long ts = System.currentTimeMillis();

        tracker.getOrCreate("alpha", ts);
        assertTrue(tracker.liveKeysAsOrderedList().contains("alpha"));
        assertFalse(tracker.lingererKeysAsOrderedList().contains("alpha"));

        // end of life should move it
        tracker.endOfLife("alpha");
        assertFalse(tracker.liveKeysAsOrderedList().contains("alpha"));
        assertTrue(tracker.lingererKeysAsOrderedList().contains("alpha"));
    }

    @Test
    public void testRemovalOfLingererAfterTimeoutClearsBuffer() throws InterruptedException {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setMaxComponents(1);
        // set a very short timeout for the test
        tracker.setTimeout(100L);

        long ts = System.currentTimeMillis();
        CyclicBuffer<String> buffer = tracker.getOrCreate("toBeRemoved", ts);
        buffer.add("one");
        buffer.add("two");
        assertEquals(2, buffer.length());

        // Adding a second component forces "toBeRemoved" into lingerers
        tracker.getOrCreate("newOne", ts + 10);
        assertTrue(tracker.lingererKeysAsOrderedList().contains("toBeRemoved"));
        assertEquals(2, tracker.lingererKeysAsOrderedList().size() - 1 + 1); // sanity

        // Wait enough for timeout to expire
        Thread.sleep(150);
        long now = System.currentTimeMillis();
        tracker.removeStaleComponents(now);

        // The lingerer should have been removed and its buffer cleared
        assertFalse(tracker.lingererKeysAsOrderedList().contains("toBeRemoved"));
        assertEquals(0, buffer.length());
    }

    @Test
    public void testProcessPriorToRemovalClearsBuffer() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setMaxComponents(1);
        tracker.setTimeout(0L); // immediate removal

        long ts = System.currentTimeMillis();
        CyclicBuffer<String> buffer = tracker.getOrCreate("buf", ts);
        buffer.add("a");
        buffer.add("b");
        assertEquals(2, buffer.length());

        // Force eviction by adding another component
        tracker.getOrCreate("other", ts + 1);
        // Now "buf" should be in lingerers; invoke removal immediately
        tracker.removeStaleComponents(System.currentTimeMillis());

        // Verify that the buffer has been cleared by processPriorToRemoval
        assertEquals(0, buffer.length());
    }

    @Test
    public void testIsComponentStaleNeverTriggersRemoval() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setMaxComponents(10);
        tracker.setTimeout(1_000_000L); // huge timeout

        long ts = System.currentTimeMillis();
        CyclicBuffer<String> buf = tracker.getOrCreate("persistent", ts);
        buf.add("x");

        // Even after a long time, because isComponentStale always returns false,
        // the component should still be present.
        tracker.removeStaleComponents(ts + 2_000_000L);
        assertNotNull(tracker.find("persistent"));
        assertEquals(1, buf.length());
    }

    @Test
    public void testFindReturnsNullAfterComponentRemoved() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setMaxComponents(1);
        tracker.setTimeout(0L); // immediate removal

        long ts = System.currentTimeMillis();
        tracker.getOrCreate("only", ts);
        // Force eviction
        tracker.getOrCreate("new", ts + 1);
        // Remove stale lingerers
        tracker.removeStaleComponents(System.currentTimeMillis());

        assertNull(tracker.find("only"));
        assertNotNull(tracker.find("new"));
    }

    @Test
    public void testAllKeysAndAllComponentsReflectCurrentState() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setMaxComponents(2);
        long ts = System.currentTimeMillis();

        tracker.getOrCreate("k1", ts);
        tracker.getOrCreate("k2", ts + 1);
        tracker.getOrCreate("k3", ts + 2); // k1 should become lingerer

        // allKeys includes both live and lingerer keys
        assertTrue(tracker.allKeys().contains("k1"));
        assertTrue(tracker.allKeys().contains("k2"));
        assertTrue(tracker.allKeys().contains("k3"));
        assertEquals(3, tracker.allKeys().size());

        // allComponents returns all live + lingerer components
        assertEquals(3, tracker.allComponents().size());
    }
}
