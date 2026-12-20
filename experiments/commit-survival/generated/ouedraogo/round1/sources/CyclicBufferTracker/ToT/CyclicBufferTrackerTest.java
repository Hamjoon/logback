package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link CyclicBufferTracker}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction and default configuration.</li>
 *   <li>Getter / setter for {@code bufferSize} and its effect on newly created buffers.</li>
 *   <li>Behaviour of {@code getOrCreate} – same key returns the same buffer.</li>
 *   <li>Maximum‑components handling – oldest live components become lingerers.</li>
 *   <li>End‑of‑life handling together with timeout‑based stale removal.</li>
 *   <li>Verification that {@code processPriorToRemoval} actually clears the buffer.</li>
 *   <li>Error condition when a negative buffer size is supplied.</li>
 * </ul>
 *
 * Only public APIs declared in the supplied source files are used – no mocks or subclassing.
 */
public class CyclicBufferTrackerTest {

    /**
     * Verify the default buffer size is 256 and a newly created CyclicBuffer respects it.
     */
    @Test
    public void testDefaultBufferSize() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        assertEquals(256, tracker.getBufferSize());

        // getOrCreate should build a CyclicBuffer with the default size
        CyclicBuffer<String> buf = tracker.getOrCreate("default", System.currentTimeMillis());
        assertEquals(256, buf.getMaxSize());

        // fill the buffer with 300 entries – only the last 256 should be retained
        for (int i = 0; i < 300; i++) {
            buf.add("msg-" + i);
        }
        assertEquals(256, buf.length());
        // the first retained element should be "msg-44"
        assertEquals("msg-44", buf.get(0));
    }

    /**
     * Changing the buffer size via {@code setBufferSize} must affect subsequently created buffers.
     */
    @Test
    public void testSetBufferSizeAffectsNewComponents() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setBufferSize(10);
        assertEquals(10, tracker.getBufferSize());

        CyclicBuffer<String> buf = tracker.getOrCreate("small", System.currentTimeMillis());
        assertEquals(10, buf.getMaxSize());

        // overflow test – after adding 15 entries only the last 10 remain
        for (int i = 0; i < 15; i++) {
            buf.add("e" + i);
        }
        assertEquals(10, buf.length());
        assertEquals("e5", buf.get(0));
    }

    /**
     * {@code getOrCreate} must return the same instance for the same key.
     */
    @Test
    public void testGetOrCreateReturnsSameInstance() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        CyclicBuffer<String> first = tracker.getOrCreate("key", System.currentTimeMillis());
        CyclicBuffer<String> second = tracker.getOrCreate("key", System.currentTimeMillis() + 1000);
        assertSame("Buffers for the same key must be identical", first, second);
    }

    /**
     * When the maximum number of components is exceeded, the oldest live component is moved to the
     * lingerers map. The ordering helpers expose this behaviour.
     */
    @Test
    public void testMaxComponentsEnforcesLingerers() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setMaxComponents(3); // force a low limit for the test

        // create four distinct keys – the first one should become a lingerer
        tracker.getOrCreate("A", System.currentTimeMillis());
        tracker.getOrCreate("B", System.currentTimeMillis());
        tracker.getOrCreate("C", System.currentTimeMillis());
        tracker.getOrCreate("D", System.currentTimeMillis());

        List<String> live = tracker.liveKeysAsOrderedList();
        List<String> linger = tracker.lingererKeysAsOrderedList();

        // "A" must have been evicted from live map
        assertFalse(live.contains("A"));
        // it must now be present in the lingerers map
        assertTrue(linger.contains("A"));

        // live keys should be in insertion order (B, C, D)
        assertEquals(3, live.size());
        assertEquals("B", live.get(0));
        assertEquals("C", live.get(1));
        assertEquals("D", live.get(2));
    }

    /**
     * After invoking {@code endOfLife} a component becomes a lingerer.
     * Once the configured timeout expires, {@code removeStaleComponents} must clear the buffer
     * and finally remove the key from the tracker.
     */
    @Test
    public void testEndOfLifeAndTimeoutRemoval() throws InterruptedException {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setMaxComponents(10);
        tracker.setTimeout(100); // 100 ms timeout for lingerers

        // create a component and populate it
        CyclicBuffer<String> buf = tracker.getOrCreate("temp", System.currentTimeMillis());
        buf.add("first");
        buf.add("second");
        assertEquals(2, buf.length());

        // mark end of life – should move to lingerers
        tracker.endOfLife("temp");
        assertTrue(tracker.lingererKeysAsOrderedList().contains("temp"));
        assertFalse(tracker.liveKeysAsOrderedList().contains("temp"));

        // wait longer than the timeout and trigger stale removal
        Thread.sleep(150);
        tracker.removeStaleComponents(System.currentTimeMillis());

        // the key must be gone from both maps
        Set<String> allKeys = tracker.allKeys();
        assertFalse(allKeys.contains("temp"));

        // the buffer must have been cleared by processPriorToRemoval
        assertEquals(0, buf.length());
    }

    /**
     * The {@code processPriorToRemoval} implementation simply clears the buffer.
     * This test verifies that the clear operation really happens during stale removal.
     */
    @Test
    public void testProcessPriorToRemovalClearsBuffer() throws InterruptedException {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setTimeout(50);
        CyclicBuffer<String> buf = tracker.getOrCreate("clearMe", System.currentTimeMillis());

        // fill the buffer
        for (int i = 0; i < 5; i++) {
            buf.add("v" + i);
        }
        assertEquals(5, buf.length());

        // move to lingerers and wait for timeout
        tracker.endOfLife("clearMe");
        Thread.sleep(70);
        tracker.removeStaleComponents(System.currentTimeMillis());

        // after removal the buffer must be empty
        assertEquals(0, buf.length());
    }

    /**
     * Supplying a negative buffer size must result in an {@link IllegalArgumentException}
     * when the tracker attempts to build a new {@link CyclicBuffer}.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testNegativeBufferSizeThrows() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setBufferSize(-5); // illegal value

        // the next getOrCreate call triggers buildComponent which will try to create a CyclicBuffer
        tracker.getOrCreate("bad", System.currentTimeMillis());
    }

    /**
     * Verify that {@code find} returns {@code null} for unknown keys and the correct buffer for known keys.
     */
    @Test
    public void testFindBehavior() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        assertNull("find should return null for unknown key", tracker.find("missing"));

        CyclicBuffer<String> created = tracker.getOrCreate("present", System.currentTimeMillis());
        assertSame("find must return the previously created buffer", created, tracker.find("present"));
    }

    /**
     * Ensure that the component count reflects live + lingerer components.
     */
    @Test
    public void testComponentCountReflectsAll() throws InterruptedException {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setMaxComponents(2);
        tracker.setTimeout(30);

        // create three components – the first becomes a lingerer due to max limit
        tracker.getOrCreate("X", System.currentTimeMillis());
        tracker.getOrCreate("Y", System.currentTimeMillis());
        tracker.getOrCreate("Z", System.currentTimeMillis());

        // at this point we have 2 live (Y, Z) and 1 lingerer (X)
        assertEquals(3, tracker.getComponentCount());

        // end of life for Y – now Y is also a lingerer
        tracker.endOfLife("Y");
        assertEquals(3, tracker.getComponentCount());

        // wait for timeout and purge
        Thread.sleep(50);
        tracker.removeStaleComponents(System.currentTimeMillis());

        // all lingerers should be gone → only Z remains live
        assertEquals(1, tracker.getComponentCount());
        assertTrue(tracker.liveKeysAsOrderedList().contains("Z"));
    }
}
