package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class CyclicBufferTrackerTest {

    /* --------------------------------------------------------------------- */
    /*  1.  Public API of CyclicBufferTracker (declared + inherited)          */
    /* --------------------------------------------------------------------- */
    // Declared public members
    //   CyclicBufferTracker()
    //   int getBufferSize()
    //   void setBufferSize(int)
    //
    // Inherited public members (from AbstractComponentTracker)
    //   int getComponentCount()
    //   CyclicBuffer<E> find(String)
    //   CyclicBuffer<E> getOrCreate(String, long)
    //   void endOfLife(String)
    //   void removeStaleComponents(long)
    //   Set<String> allKeys()
    //   java.util.Collection<CyclicBuffer<E>> allComponents()
    //   long getTimeout()
    //   void setTimeout(long)
    //   int getMaxComponents()
    //   void setMaxComponents(int)

    /* --------------------------------------------------------------------- */
    /*  2.  Basic functionality tests                                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDefaultBufferSize() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        assertEquals("Default buffer size should be 256", 256, tracker.getBufferSize());
    }

    @Test
    public void testSetAndGetBufferSize() {
        CyclicBufferTracker<Integer> tracker = new CyclicBufferTracker<>();
        tracker.setBufferSize(128);
        assertEquals(128, tracker.getBufferSize());
    }

    @Test
    public void testGetOrCreateCreatesNewCyclicBuffer() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        String key = "testKey";
        CyclicBuffer<String> buffer = tracker.getOrCreate(key, System.currentTimeMillis());
        assertNotNull(buffer);
        assertEquals("Buffer size must match tracker's bufferSize", tracker.getBufferSize(), buffer.getMaxSize());
    }

    @Test
    public void testGetOrCreateReturnsSameInstanceForSameKey() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        String key = "sameKey";
        CyclicBuffer<String> first = tracker.getOrCreate(key, System.currentTimeMillis());
        CyclicBuffer<String> second = tracker.getOrCreate(key, System.currentTimeMillis());
        assertSame("Subsequent calls with same key must return same buffer", first, second);
    }

    @Test
    public void testFindReturnsNullWhenKeyNotPresent() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        assertNull("find should return null for unknown key", tracker.find("unknown"));
    }

    @Test
    public void testFindReturnsBufferAfterCreation() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        String key = "findKey";
        CyclicBuffer<String> created = tracker.getOrCreate(key, System.currentTimeMillis());
        CyclicBuffer<String> found = tracker.find(key);
        assertSame(created, found);
    }

    @Test
    public void testLiveKeysOrderedListReflectsInsertionOrder() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.getOrCreate("first", System.currentTimeMillis());
        tracker.getOrCreate("second", System.currentTimeMillis());
        tracker.getOrCreate("third", System.currentTimeMillis());

        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        assertEquals(3, liveKeys.size());
        assertEquals("first", liveKeys.get(0));
        assertEquals("second", liveKeys.get(1));
        assertEquals("third", liveKeys.get(2));
    }

    @Test
    public void testEndOfLifeMovesKeyToLingerers() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        String key = "toEnd";
        tracker.getOrCreate(key, System.currentTimeMillis());

        // Pre‑condition: key is live
        assertTrue(tracker.liveKeysAsOrderedList().contains(key));
        assertFalse(tracker.lingererKeysAsOrderedList().contains(key));

        tracker.endOfLife(key);

        // After endOfLife the key should be removed from live and appear in lingerers
        assertFalse(tracker.liveKeysAsOrderedList().contains(key));
        assertTrue(tracker.lingererKeysAsOrderedList().contains(key));
    }

    @Test
    public void testRemoveStaleComponentsClearsAndRemovesLingerer() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        // make timeout very short so we can force removal deterministically
        tracker.setTimeout(1L); // 1 millisecond

        String key = "staleKey";
        CyclicBuffer<String> buffer = tracker.getOrCreate(key, System.currentTimeMillis());
        buffer.add("event1");
        buffer.add("event2");
        assertEquals(2, buffer.length());

        tracker.endOfLife(key);

        // Fast‑forward time beyond the timeout
        long now = System.currentTimeMillis() + 10L;
        tracker.removeStaleComponents(now);

        // The buffer should have been cleared by processPriorToRemoval
        assertEquals("Buffer must be cleared when removed as stale", 0, buffer.length());

        // Lingerer map must no longer contain the key
        assertFalse(tracker.lingererKeysAsOrderedList().contains(key));
    }

    @Test
    public void testComponentCountReflectsLiveAndLingererSizes() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.getOrCreate("a", System.currentTimeMillis());
        tracker.getOrCreate("b", System.currentTimeMillis());
        assertEquals(2, tracker.getComponentCount());

        tracker.endOfLife("a");
        // after endOfLife the component is still counted (it is now a lingerer)
        assertEquals(2, tracker.getComponentCount());

        // Force removal
        tracker.setTimeout(1L);
        tracker.removeStaleComponents(System.currentTimeMillis() + 10L);
        assertEquals(1, tracker.getComponentCount()); // only "b" remains
    }

    @Test
    public void testAllKeysReflectsBothLiveAndLingererKeys() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.getOrCreate("live1", System.currentTimeMillis());
        tracker.getOrCreate("live2", System.currentTimeMillis());

        tracker.endOfLife("live1");
        tracker.setTimeout(1L);
        tracker.removeStaleComponents(System.currentTimeMillis() + 10L);

        Set<String> keys = tracker.allKeys();
        assertTrue(keys.contains("live2"));
        assertFalse(keys.contains("live1")); // removed as stale
    }

    @Test
    public void testAllComponentsReturnsAllCurrentBuffers() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        CyclicBuffer<String> buf1 = tracker.getOrCreate("c1", System.currentTimeMillis());
        CyclicBuffer<String> buf2 = tracker.getOrCreate("c2", System.currentTimeMillis());

        assertTrue(tracker.allComponents().contains(buf1));
        assertTrue(tracker.allComponents().contains(buf2));
    }

    /* --------------------------------------------------------------------- */
    /*  3.  Edge‑case and exception tests                                    */
    /* --------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testSetBufferSizeZeroLeadsToExceptionOnComponentCreation() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setBufferSize(0); // CyclicBuffer with size 0 is illegal
        tracker.getOrCreate("bad", System.currentTimeMillis()); // should throw
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetBufferSizeNegativeLeadsToExceptionOnComponentCreation() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setBufferSize(-5);
        tracker.getOrCreate("negative", System.currentTimeMillis()); // should throw
    }

    @Test
    public void testChangingBufferSizeDoesNotAffectExistingBuffers() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setBufferSize(50);
        CyclicBuffer<String> first = tracker.getOrCreate("first", System.currentTimeMillis());
        assertEquals(50, first.getMaxSize());

        // Change tracker buffer size after the first buffer has been created
        tracker.setBufferSize(100);
        CyclicBuffer<String> second = tracker.getOrCreate("second", System.currentTimeMillis());

        assertEquals(50, first.getMaxSize()); // unchanged
        assertEquals(100, second.getMaxSize()); // new size applied
    }

    @Test
    public void testMaxComponentsLimitEnforced() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setMaxComponents(3); // small limit for test

        tracker.getOrCreate("k1", System.currentTimeMillis());
        tracker.getOrCreate("k2", System.currentTimeMillis());
        tracker.getOrCreate("k3", System.currentTimeMillis());

        // At this point we have reached the limit
        assertEquals(3, tracker.getComponentCount());

        // Adding a fourth key should cause the oldest live component to be evicted
        tracker.getOrCreate("k4", System.currentTimeMillis());

        // The exact eviction policy is defined in AbstractComponentTracker; we
        // only assert that the count never exceeds the configured maximum.
        assertTrue("Component count must never exceed maxComponents",
                tracker.getComponentCount() <= 3);
    }

    @Test
    public void testResizeBufferAfterCreationWorks() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setBufferSize(5);
        CyclicBuffer<String> buffer = tracker.getOrCreate("resize", System.currentTimeMillis());

        // Fill buffer to its capacity
        for (int i = 0; i < 5; i++) {
            buffer.add("msg" + i);
        }
        assertEquals(5, buffer.length());

        // Resize to a larger capacity and verify new capacity
        buffer.resize(10);
        assertEquals(10, buffer.getMaxSize());

        // Existing elements should still be present
        assertEquals("msg0", buffer.get(0));
        assertEquals("msg4", buffer.get(4));
    }

    @Test
    public void testClearIsInvokedDuringStaleRemoval() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setTimeout(1L);
        String key = "clearTest";
        CyclicBuffer<String> buffer = tracker.getOrCreate(key, System.currentTimeMillis());
        buffer.add("a");
        buffer.add("b");
        assertEquals(2, buffer.length());

        tracker.endOfLife(key);
        tracker.removeStaleComponents(System.currentTimeMillis() + 10L);

        // The buffer should have been cleared by processPriorToRemoval()
        assertEquals(0, buffer.length());
    }

    /* --------------------------------------------------------------------- */
    /*  4.  Helper assertions (none needed – using JUnit asserts directly)   */
    /* --------------------------------------------------------------------- */
}
