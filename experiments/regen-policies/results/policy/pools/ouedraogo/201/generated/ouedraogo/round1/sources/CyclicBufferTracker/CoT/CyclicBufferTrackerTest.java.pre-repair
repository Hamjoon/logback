package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CyclicBufferTrackerTest {

    /* -------------------------------------------------------------
     *  Extracted public methods of CyclicBufferTracker
     *  -------------------------------------------------------------
     *  public CyclicBufferTracker()
     *  public int getBufferSize()
     *  public void setBufferSize(int bufferSize)
     *
     *  (Inherited public API from AbstractComponentTracker)
     *  public int getComponentCount()
     *  public C find(String key)
     *  public C getOrCreate(String key, long timestamp)
     *  public void endOfLife(String key)
     *  public void removeStaleComponents(long now)
     *  public Set<String> allKeys()
     *  public Collection<C> allComponents()
     *  public long getTimeout()
     *  public void setTimeout(long timeout)
     *  public int getMaxComponents()
     *  public void setMaxComponents(int maxComponents)
     * ------------------------------------------------------------- */

    /**
     * Verify default construction values.
     */
    @Test
    public void testConstructorDefaults() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        assertEquals("Default buffer size should be 256",
                256, tracker.getBufferSize());
        assertEquals("Default max components should be 64",
                64, tracker.getMaxComponents());
        assertTrue("Live keys list should be empty initially",
                tracker.liveKeysAsOrderedList().isEmpty());
        assertTrue("Lingerer keys list should be empty initially",
                tracker.lingererKeysAsOrderedList().isEmpty());
    }

    /**
     * Basic getter / setter test for buffer size.
     */
    @Test
    public void testGetSetBufferSize() {
        CyclicBufferTracker<Integer> tracker = new CyclicBufferTracker<>();
        tracker.setBufferSize(128);
        assertEquals(128, tracker.getBufferSize());
    }

    /**
     * The buffer created by {@code getOrCreate} must respect the
     * configured {@code bufferSize}.
     */
    @Test
    public void testBuildComponentUsesBufferSize() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setBufferSize(10);
        CyclicBuffer<String> buffer = tracker.getOrCreate("testKey", System.currentTimeMillis());
        assertNotNull(buffer);
        assertEquals("CyclicBuffer max size must match the configured bufferSize",
                10, buffer.getMaxSize());
    }

    /**
     * Re‑requesting the same key must return the same buffer instance.
     */
    @Test
    public void testGetOrCreateSameKeyReturnsSameInstance() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        CyclicBuffer<String> first = tracker.getOrCreate("dupKey", System.currentTimeMillis());
        CyclicBuffer<String> second = tracker.getOrCreate("dupKey", System.currentTimeMillis() + 1000);
        assertSame("Subsequent calls with the same key should return the same instance", first, second);
    }

    /**
     * End of life must clear the buffer (processPriorToRemoval) and remove
     * the key from the live map.
     */
    @Test
    public void testEndOfLifeClearsBufferAndRemovesKey() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        String key = "toRemove";
        CyclicBuffer<String> buffer = tracker.getOrCreate(key, System.currentTimeMillis());
        buffer.add("event");
        assertEquals(1, buffer.length());

        // keep a reference to the buffer before it is removed
        tracker.endOfLife(key);

        // after endOfLife the buffer should have been cleared
        assertEquals("Buffer should be cleared by processPriorToRemoval", 0, buffer.length());

        // and the key should no longer be present
        assertNull("find() should return null after endOfLife", tracker.find(key));
        assertFalse("Live keys should not contain the removed key",
                tracker.liveKeysAsOrderedList().contains(key));
    }

    /**
     * Removing stale components must not delete anything because
     * {@code isComponentStale} always returns {@code false}.
     */
    @Test
    public void testRemoveStaleComponentsDoesNotRemoveWhenNotStale() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setMaxComponents(3); // small limit to trigger eviction logic if it existed
        tracker.getOrCreate("k1", System.currentTimeMillis());
        tracker.getOrCreate("k2", System.currentTimeMillis());
        tracker.getOrCreate("k3", System.currentTimeMillis());
        tracker.getOrCreate("k4", System.currentTimeMillis()); // exceeds maxComponents

        // At this point the tracker may have evicted an older component
        // (implementation of AbstractComponentTracker does that). However,
        // stale‑removal must not remove anything because isComponentStale==false.
        int countBefore = tracker.getComponentCount();
        tracker.removeStaleComponents(System.currentTimeMillis());
        int countAfter = tracker.getComponentCount();

        assertEquals("removeStaleComponents must not change component count when none are stale",
                countBefore, countAfter);
    }

    /**
     * Setting an illegal buffer size (<=0) should cause the underlying
     * CyclicBuffer constructor to throw {@link IllegalArgumentException}
     * when a component is created.
     */
    @Test(expected = IllegalArgumentException.class)
    public void testSetBufferSizeZeroThrowsOnGetOrCreate() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setBufferSize(0);
        // The exception is thrown inside buildComponent -> new CyclicBuffer(0)
        tracker.getOrCreate("badKey", System.currentTimeMillis());
    }

    /**
     * Verify that live keys are returned in insertion order.
     */
    @Test
    public void testLiveKeysOrderPreserved() {
        CyclicBufferTracker<Integer> tracker = new CyclicBufferTracker<>();
        tracker.getOrCreate("first", System.currentTimeMillis());
        tracker.getOrCreate("second", System.currentTimeMillis());
        tracker.getOrCreate("third", System.currentTimeMillis());

        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        assertThat(liveKeys, contains("first", "second", "third"));
    }

    /**
     * Lingerer keys list should be empty because this tracker never
     * moves components to the lingerers map (no staleness detection).
     */
    @Test
    public void testLingererKeysInitiallyEmpty() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        assertTrue("Lingerer keys list must be empty initially",
                tracker.lingererKeysAsOrderedList().isEmpty());
    }

    /**
     * Passing a {@code null} key to {@code getOrCreate} should result in a
     * {@link NullPointerException} (the underlying map does not accept null keys).
     */
    @Test(expected = NullPointerException.class)
    public void testGetOrCreateNullKeyThrows() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.getOrCreate(null, System.currentTimeMillis());
    }

    /**
     * Verify that {@code find} returns {@code null} for unknown keys.
     */
    @Test
    public void testFindUnknownKeyReturnsNull() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        assertNull("find() must return null for a key that was never added",
                tracker.find("nonexistent"));
    }

    /**
     * Verify that {@code allKeys} reflects the current live keys.
     */
    @Test
    public void testAllKeysReflectLiveKeys() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.getOrCreate("a", System.currentTimeMillis());
        tracker.getOrCreate("b", System.currentTimeMillis());

        assertEquals("allKeys() should contain exactly the live keys",
                tracker.liveKeysAsOrderedList().size(),
                tracker.allKeys().size());
        assertThat(tracker.allKeys(), containsInAnyOrder("a", "b"));
    }

    /**
     * Verify that {@code allComponents} returns the actual buffer instances.
     */
    @Test
    public void testAllComponents() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        CyclicBuffer<String> bufA = tracker.getOrCreate("A", System.currentTimeMillis());
        CyclicBuffer<String> bufB = tracker.getOrCreate("B", System.currentTimeMillis());

        assertThat(tracker.allComponents(), hasItems(bufA, bufB));
        assertEquals(2, tracker.getComponentCount());
    }

    /**
     * Verify timeout getter / setter work (inherited from AbstractComponentTracker).
     */
    @Test
    public void testTimeoutGetterSetter() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        long original = tracker.getTimeout();
        long newTimeout = original + 1000L;
        tracker.setTimeout(newTimeout);
        assertEquals(newTimeout, tracker.getTimeout());
    }
}
