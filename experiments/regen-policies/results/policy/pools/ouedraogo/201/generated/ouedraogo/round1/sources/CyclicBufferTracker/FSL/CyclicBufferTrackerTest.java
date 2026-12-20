package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

public class CyclicBufferTrackerTest {

    /**
     * Verify the default buffer size and the ability to change it.
     */
    @Test
    public void testDefaultAndCustomBufferSize() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        assertEquals(CyclicBufferTracker.DEFAULT_BUFFER_SIZE, tracker.getBufferSize());

        tracker.setBufferSize(10);
        assertEquals(10, tracker.getBufferSize());
    }

    /**
     * The CyclicBuffer created by the tracker must respect the configured buffer size.
     */
    @Test
    public void testComponentCreationRespectsBufferSize() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setBufferSize(3);

        long now = System.currentTimeMillis();
        CyclicBuffer<String> buffer = tracker.getOrCreate("myKey", now);
        assertNotNull(buffer);
        assertEquals(3, buffer.getMaxSize());

        // Fill the buffer to its capacity
        buffer.add("A");
        buffer.add("B");
        buffer.add("C");
        assertEquals(3, buffer.length());

        // Adding a fourth element should overwrite the oldest (cyclic behaviour)
        buffer.add("D");
        assertEquals(3, buffer.length());
        // The buffer now contains B, C, D (order depends on implementation; we just check presence)
        List<String> asList = buffer.asList();
        assertTrue(asList.contains("B"));
        assertTrue(asList.contains("C"));
        assertTrue(asList.contains("D"));
    }

    /**
     * Verify live‑to‑linger transition via {@code endOfLife} and eventual cleanup
     * when the lingering timeout expires.
     */
    @Test
    public void testEndOfLifeAndStaleRemoval() throws InterruptedException {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setTimeout(50); // very short timeout for the test

        long now = System.currentTimeMillis();
        tracker.getOrCreate("alpha", now);
        tracker.getOrCreate("beta", now + 1);

        // Both keys should be live
        List<String> live = tracker.liveKeysAsOrderedList();
        assertEquals(2, live.size());
        assertTrue(live.contains("alpha"));
        assertTrue(live.contains("beta"));
        assertTrue(tracker.lingererKeysAsOrderedList().isEmpty());

        // Move "alpha" to lingerers
        tracker.endOfLife("alpha");
        live = tracker.liveKeysAsOrderedList();
        List<String> linger = tracker.lingererKeysAsOrderedList();
        assertEquals(1, live.size());
        assertEquals("beta", live.get(0));
        assertEquals(1, linger.size());
        assertEquals("alpha", linger.get(0));

        // Wait for the timeout to expire and then trigger stale removal
        Thread.sleep(60);
        tracker.removeStaleComponents(System.currentTimeMillis());

        // Lingerer map must be empty after removal
        assertTrue(tracker.lingererKeysAsOrderedList().isEmpty());

        // The component associated with "alpha" must have been cleared
        CyclicBuffer<String> alphaBuffer = tracker.find("alpha");
        assertNull(alphaBuffer); // after removal, find should return null
    }

    /**
     * Verify that the tracker respects the maximum number of live components.
     * When the limit is exceeded the oldest live component should be moved to the
     * lingerers map.
     */
    @Test
    public void testMaxComponentsEviction() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setMaxComponents(3);
        tracker.setTimeout(1000); // large enough not to interfere

        long base = System.currentTimeMillis();
        tracker.getOrCreate("one", base);
        tracker.getOrCreate("two", base + 1);
        tracker.getOrCreate("three", base + 2);

        List<String> live = tracker.liveKeysAsOrderedList();
        assertEquals(List.of("one", "two", "three"), live);
        assertTrue(tracker.lingererKeysAsOrderedList().isEmpty());

        // Adding a fourth component forces eviction of the oldest live component ("one")
        tracker.getOrCreate("four", base + 3);
        live = tracker.liveKeysAsOrderedList();
        assertEquals(List.of("two", "three", "four"), live);
        List<String> linger = tracker.lingererKeysAsOrderedList();
        assertEquals(1, linger.size());
        assertEquals("one", linger.get(0));

        // Explicitly end of life for "two"
        tracker.endOfLife("two");
        live = tracker.liveKeysAsOrderedList();
        assertEquals(List.of("three", "four"), live);
        linger = tracker.lingererKeysAsOrderedList();
        assertEquals(2, linger.size());
        assertTrue(linger.contains("one"));
        assertTrue(linger.contains("two"));
    }

    /**
     * Ensure that {@code processPriorToRemoval} clears the buffer before it is
     * finally removed from the tracker.
     */
    @Test
    public void testProcessPriorToRemovalClearsBuffer() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setTimeout(10); // short timeout

        long now = System.currentTimeMillis();
        CyclicBuffer<String> buffer = tracker.getOrCreate("temp", now);
        buffer.add("x");
        buffer.add("y");
        assertEquals(2, buffer.length());

        // Move the component to lingerers
        tracker.endOfLife("temp");

        // Wait for the timeout and trigger stale removal
        try {
            Thread.sleep(20);
        } catch (InterruptedException ignored) { }
        tracker.removeStaleComponents(System.currentTimeMillis());

        // After removal the component should have been cleared (length == 0)
        // The instance still exists (it was passed to processPriorToRemoval), we can still inspect it
        assertEquals(0, buffer.length());

        // The tracker should no longer be able to find the component
        assertNull(tracker.find("temp"));
    }

    /**
     * Verify that {@code find} returns the same instance that was created via
     * {@code getOrCreate} and that {@code allKeys} and {@code allComponents}
     * reflect the current state.
     */
    @Test
    public void testFindAllKeysAndAllComponents() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        long now = System.currentTimeMillis();

        CyclicBuffer<String> a = tracker.getOrCreate("A", now);
        CyclicBuffer<String> b = tracker.getOrCreate("B", now + 1);

        assertSame(a, tracker.find("A"));
        assertSame(b, tracker.find("B"));

        Set<String> keys = tracker.allKeys();
        assertEquals(2, keys.size());
        assertTrue(keys.contains("A"));
        assertTrue(keys.contains("B"));

        // allComponents should contain the same instances
        assertTrue(tracker.allComponents().contains(a));
        assertTrue(tracker.allComponents().contains(b));
    }
}
