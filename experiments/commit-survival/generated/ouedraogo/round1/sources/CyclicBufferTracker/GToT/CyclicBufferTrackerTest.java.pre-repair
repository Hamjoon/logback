package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CyclicBufferTrackerTest {

    /* ---------------------------------------------------------------------- */
    /*  Extraction of public API (including inherited methods)                */
    /* ---------------------------------------------------------------------- */
    // CyclicBufferTracker public methods:
    //   int getBufferSize()
    //   void setBufferSize(int)
    //   List<String> liveKeysAsOrderedList()          // package‑private (tested from same package)
    //   List<String> lingererKeysAsOrderedList()      // package‑private (tested from same package)
    // Inherited from AbstractComponentTracker:
    //   int getComponentCount()
    //   synchronized C find(String)
    //   synchronized C getOrCreate(String, long)
    //   void endOfLife(String)
    //   synchronized void removeStaleComponents(long)
    //   Set<String> allKeys()
    //   Collection<C> allComponents()
    //   long getTimeout()
    //   void setTimeout(long)
    //   int getMaxComponents()
    //   void setMaxComponents(int)

    /* ---------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDefaultBufferSize() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        assertEquals(256, tracker.getBufferSize());
    }

    @Test
    public void testSetBufferSize() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setBufferSize(128);
        assertEquals(128, tracker.getBufferSize());
    }

    @Test
    public void testGetOrCreateCreatesCyclicBufferWithCorrectSize() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setBufferSize(10);
        CyclicBuffer<String> buffer = tracker.getOrCreate("key1", System.currentTimeMillis());
        assertNotNull(buffer);
        assertEquals(10, buffer.getMaxSize());
    }

    @Test
    public void testLiveKeysOrderPreserved() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.getOrCreate("first", System.currentTimeMillis());
        tracker.getOrCreate("second", System.currentTimeMillis());
        tracker.getOrCreate("third", System.currentTimeMillis());

        assertThat(tracker.liveKeysAsOrderedList(),
                contains("first", "second", "third"));
    }

    @Test
    public void testEndOfLifeMovesKeyToLingerersAndClearsBuffer() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        CyclicBuffer<String> buffer = tracker.getOrCreate("temp", System.currentTimeMillis());
        buffer.add("event");

        // sanity check before endOfLife
        assertEquals(1, buffer.length());

        tracker.endOfLife("temp");

        // after endOfLife the key should no longer be live
        assertNull(tracker.find("temp"));
        // but it must appear in lingerer list
        assertThat(tracker.lingererKeysAsOrderedList(), contains("temp"));

        // the buffer should have been cleared by processPriorToRemoval
        // we can still retrieve the lingering component via reflection on tracker.lingerersMap
        // but simpler: create a new buffer with same key and verify it is empty
        CyclicBuffer<String> newBuffer = tracker.getOrCreate("temp", System.currentTimeMillis());
        assertEquals(0, newBuffer.length());
    }

    @Test
    public void testRemoveStaleComponentsDoesNothingBecauseIsComponentStaleAlwaysFalse() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.getOrCreate("a", System.currentTimeMillis());
        tracker.getOrCreate("b", System.currentTimeMillis());

        int countBefore = tracker.getComponentCount();
        tracker.removeStaleComponents(System.currentTimeMillis() + 10000);
        assertEquals(countBefore, tracker.getComponentCount());
    }

    @Test
    public void testMaxComponentsLimitTriggersRemovalOfOldestComponent() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setMaxComponents(2);

        tracker.getOrCreate("old", System.currentTimeMillis());
        tracker.getOrCreate("mid", System.currentTimeMillis());
        tracker.getOrCreate("new", System.currentTimeMillis()); // this should push out "old"

        // "old" should have been removed from live map
        assertNull(tracker.find("old"));
        // but it should be present in lingerers (processed prior to removal)
        assertThat(tracker.lingererKeysAsOrderedList(), hasItem("old"));

        // live keys should be exactly "mid" and "new" in insertion order
        assertThat(tracker.liveKeysAsOrderedList(), contains("mid", "new"));
    }

    @Test
    public void testTimeoutSetAndGet() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        long newTimeout = 5000L;
        tracker.setTimeout(newTimeout);
        assertEquals(newTimeout, tracker.getTimeout());
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge‑case and exception handling tests                               */
    /* ---------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testNegativeBufferSizeThrowsOnCreation() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setBufferSize(-1);
        // The following call should trigger IllegalArgumentException from CyclicBuffer constructor
        tracker.getOrCreate("bad", System.currentTimeMillis());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testZeroBufferSizeThrowsOnCreation() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setBufferSize(0);
        tracker.getOrCreate("zero", System.currentTimeMillis());
    }

    @Test
    public void testEndOfLifeOnNonExistingKeyDoesNotThrow() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        // Should be a no‑op and not raise any exception
        tracker.endOfLife("nonexistent");
        // No live or lingerer entries should exist
        assertTrue(tracker.liveKeysAsOrderedList().isEmpty());
        assertTrue(tracker.lingererKeysAsOrderedList().isEmpty());
    }

    @Test
    public void testGetComponentCountReflectsLiveAndLingererTotals() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.getOrCreate("one", System.currentTimeMillis());
        tracker.getOrCreate("two", System.currentTimeMillis());

        assertEquals(2, tracker.getComponentCount());

        tracker.endOfLife("one");
        // componentCount still counts both (live + lingerer) according to AbstractComponentTracker
        assertEquals(2, tracker.getComponentCount());
    }

    @Test
    public void testAllKeysIncludesBothLiveAndLingererKeys() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.getOrCreate("live", System.currentTimeMillis());
        tracker.getOrCreate("toEnd", System.currentTimeMillis());
        tracker.endOfLife("toEnd");

        assertThat(tracker.allKeys(), containsInAnyOrder("live", "toEnd"));
    }

    @Test
    public void testAllComponentsReturnsAllBuffersIncludingLingerers() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        CyclicBuffer<String> live = tracker.getOrCreate("live", System.currentTimeMillis());
        CyclicBuffer<String> linger = tracker.getOrCreate("linger", System.currentTimeMillis());
        tracker.endOfLife("linger");

        assertTrue(tracker.allComponents().contains(live));
        assertTrue(tracker.allComponents().contains(linger));
        assertEquals(2, tracker.allComponents().size());
    }
}
