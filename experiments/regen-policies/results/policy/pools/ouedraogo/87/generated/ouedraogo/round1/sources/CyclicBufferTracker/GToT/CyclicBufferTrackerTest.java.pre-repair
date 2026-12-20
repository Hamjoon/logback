package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link CyclicBufferTracker}.
 *
 * The tests cover:
 *   • All public methods declared in {@code CyclicBufferTracker} and those
 *     inherited from {@code AbstractComponentTracker}.
 *   • Typical usage scenarios.
 *   • Edge‑case and exception handling (negative buffer size, max‑component limit,
 *     null keys, etc.).
 *
 * The test class resides in the same package as the class under test, which
 * allows us to invoke the package‑private helper methods
 * {@code liveKeysAsOrderedList()} and {@code lingererKeysAsOrderedList()}.
 */
public class CyclicBufferTrackerTest {

    /* ----------------------------------------------------------------------
     *  1.  Constructor & default values
     * ---------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorAndDefaults() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        // defaults defined in the class
        assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, tracker.getBufferSize());
        assertEquals(CyclicBufferTracker.DEFAULT_NUMBER_OF_BUFFERS,
                     tracker.getMaxComponents());
        // no components have been created yet
        assertEquals(0, tracker.getComponentCount());
        assertTrue(tracker.allKeys().isEmpty());
    }

    /* ----------------------------------------------------------------------
     *  2.  getBufferSize / setBufferSize
     * ---------------------------------------------------------------------- */

    @Test
    public void testSetAndGetBufferSize() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setBufferSize(128);
        assertEquals(128, tracker.getBufferSize());

        // verify that the new size is honoured when a buffer is created
        CyclicBuffer<String> buf = tracker.getOrCreate("myKey", System.currentTimeMillis());
        assertEquals(128, buf.getMaxSize());
    }

    @Test(expected = IllegalArgumentException.class)
    public void testSetBufferSizeNegativeThrowsOnCreation() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setBufferSize(-10);                // allowed – no validation here
        // the next line should trigger CyclicBuffer's IllegalArgumentException
        tracker.getOrCreate("badKey", System.currentTimeMillis());
    }

    /* ----------------------------------------------------------------------
     *  3.  getOrCreate – basic behaviour
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetOrCreateCreatesAndReturnsBuffer() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        CyclicBuffer<String> buf = tracker.getOrCreate("alpha", System.currentTimeMillis());

        assertNotNull(buf);
        assertEquals(tracker.getBufferSize(), buf.getMaxSize());
        assertEquals(1, tracker.getComponentCount());
        assertTrue(tracker.allKeys().contains("alpha"));
        assertEquals("alpha", tracker.liveKeysAsOrderedList().get(0));
    }

    @Test
    public void testGetOrCreateReturnsSameInstanceForSameKey() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        CyclicBuffer<String> first = tracker.getOrCreate("beta", System.currentTimeMillis());
        CyclicBuffer<String> second = tracker.getOrCreate("beta", System.currentTimeMillis());

        assertSame(first, second);
        assertEquals(1, tracker.getComponentCount());
    }

    @Test(expected = NullPointerException.class)
    public void testGetOrCreateRejectsNullKey() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.getOrCreate(null, System.currentTimeMillis());
    }

    /* ----------------------------------------------------------------------
     *  4.  Max‑component limit enforcement
     * ---------------------------------------------------------------------- */

    @Test
    public void testMaxComponentsLimitEnforced() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setMaxComponents(2);   // limit to two live buffers

        CyclicBuffer<String> buf1 = tracker.getOrCreate("k1", System.currentTimeMillis());
        CyclicBuffer<String> buf2 = tracker.getOrCreate("k2", System.currentTimeMillis());

        // both buffers should be present
        assertEquals(2, tracker.getComponentCount());
        assertNotNull(tracker.find("k1"));
        assertNotNull(tracker.find("k2"));

        // Adding a third key forces the tracker to drop the oldest one (k1)
        CyclicBuffer<String> buf3 = tracker.getOrCreate("k3", System.currentTimeMillis());

        // component count stays at the configured maximum
        assertEquals(2, tracker.getComponentCount());

        // k1 should have been removed and cleared
        assertNull(tracker.find("k1"));
        assertEquals(0, buf1.length());   // cleared by processPriorToRemoval

        // k2 and k3 remain live
        assertNotNull(tracker.find("k2"));
        assertNotNull(tracker.find("k3"));
    }

    /* ----------------------------------------------------------------------
     *  5.  endOfLife – moving a component to the lingerers map
     * ---------------------------------------------------------------------- */

    @Test
    public void testEndOfLifeMovesToLingerersAndClearsBuffer() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        CyclicBuffer<String> buf = tracker.getOrCreate("temp", System.currentTimeMillis());

        // populate the buffer
        buf.add("one");
        buf.add("two");
        assertEquals(2, buf.length());

        // end of life for the key
        tracker.endOfLife("temp");

        // buffer must be cleared
        assertEquals(0, buf.length());

        // key should no longer be in the live map
        assertFalse(tracker.liveKeysAsOrderedList().contains("temp"));
        // but it should appear in the lingerers map
        List<String> lingererKeys = tracker.lingererKeysAsOrderedList();
        assertThat(lingererKeys, hasItem("temp"));
    }

    /* ----------------------------------------------------------------------
     *  6.  removeStaleComponents – no‑op because isComponentStale always false
     * ---------------------------------------------------------------------- */

    @Test
    public void testRemoveStaleComponentsDoesNotRemoveAnything() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.getOrCreate("a", System.currentTimeMillis());
        tracker.getOrCreate("b", System.currentTimeMillis());

        // invoke removal with an arbitrary timestamp
        tracker.removeStaleComponents(System.currentTimeMillis());

        // both components must still be present
        assertEquals(2, tracker.getComponentCount());
        assertTrue(tracker.allKeys().containsAll(java.util.Arrays.asList("a", "b")));
    }

    /* ----------------------------------------------------------------------
     *  7.  liveKeysAsOrderedList & lingererKeysAsOrderedList ordering
     * ---------------------------------------------------------------------- */

    @Test
    public void testLiveKeysOrderedListPreservesInsertionOrder() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.getOrCreate("first", System.currentTimeMillis());
        tracker.getOrCreate("second", System.currentTimeMillis());
        tracker.getOrCreate("third", System.currentTimeMillis());

        List<String> live = tracker.liveKeysAsOrderedList();
        assertThat(live, contains("first", "second", "third"));
    }

    @Test
    public void testLingererKeysOrderedListPreservesInsertionOrder() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.getOrCreate("x", System.currentTimeMillis());
        tracker.getOrCreate("y", System.currentTimeMillis());

        tracker.endOfLife("x");
        tracker.endOfLife("y");

        List<String> linger = tracker.lingererKeysAsOrderedList();
        assertThat(linger, contains("x", "y"));
    }

    /* ----------------------------------------------------------------------
     *  8.  Timeout handling (basic sanity – default timeout is inherited)
     * ---------------------------------------------------------------------- */

    @Test
    public void testTimeoutGetAndSet() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        long original = tracker.getTimeout();            // default defined in AbstractComponentTracker
        long newTimeout = original + 1000L;
        tracker.setTimeout(newTimeout);
        assertEquals(newTimeout, tracker.getTimeout());
    }
}
