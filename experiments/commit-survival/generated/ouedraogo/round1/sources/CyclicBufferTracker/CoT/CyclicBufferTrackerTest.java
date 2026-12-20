package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class CyclicBufferTrackerTest {

    /**
     * 1. List of public methods (including inherited ones) that are relevant for testing:
     *
     *   - CyclicBufferTracker()                         // constructor
     *   - int getBufferSize()
     *   - void setBufferSize(int bufferSize)
     *
     *   Inherited from AbstractComponentTracker:
     *   - int getComponentCount()
     *   - C find(String key)
     *   - C getOrCreate(String key, long timestamp)
     *   - void endOfLife(String key)
     *   - void removeStaleComponents(long now)
     *   - Set<String> allKeys()
     *   - Collection<C> allComponents()
     *   - long getTimeout()
     *   - void setTimeout(long timeout)
     *   - int getMaxComponents()
     *   - void setMaxComponents(int maxComponents)
     *
     *   Package‑private helpers (used only inside tests):
     *   - List<String> liveKeysAsOrderedList()
     *   - List<String> lingererKeysAsOrderedList()
     */

    /* --------------------------------------------------------------------- */
    /* Basic tests for the public API defined directly in CyclicBufferTracker */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDefaultConstructorSetsDefaults() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        // default buffer size = 256
        assertEquals("Default buffer size should be 256", 256, tracker.getBufferSize());

        // default max number of buffers = 64 (set in constructor via super)
        assertEquals("Default max components should be 64", 64, tracker.getMaxComponents());
    }

    @Test
    public void testSetAndGetBufferSize() {
        CyclicBufferTracker<Integer> tracker = new CyclicBufferTracker<>();
        tracker.setBufferSize(128);
        assertEquals(128, tracker.getBufferSize());
    }

    /* --------------------------------------------------------------- */
    /* Tests that involve the AbstractComponentTracker behaviour       */
    /* --------------------------------------------------------------- */

    @Test
    public void testGetOrCreateCreatesCyclicBufferWithCorrectSize() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        // change buffer size to a known value
        tracker.setBufferSize(50);

        String key = "testKey";
        long ts = System.currentTimeMillis();

        CyclicBuffer<String> buffer = tracker.getOrCreate(key, ts);
        assertNotNull("Buffer should not be null", buffer);
        assertEquals("Buffer max size must match the configured size", 50, buffer.getMaxSize());

        // the key must appear in the live‑keys list
        List<String> live = tracker.liveKeysAsOrderedList();
        assertThat(live, hasItem(key));
    }

    @Test
    public void testGetOrCreateReturnsSameInstanceForSameKey() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        String key = "duplicateKey";
        long ts = System.currentTimeMillis();

        CyclicBuffer<String> first = tracker.getOrCreate(key, ts);
        CyclicBuffer<String> second = tracker.getOrCreate(key, ts + 1000); // timestamp ignored for same key

        assertSame("Subsequent calls with the same key must return the same instance", first, second);
    }

    @Test
    public void testLiveAndLingererKeyListsBehaviour() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        String key = "myKey";
        tracker.getOrCreate(key, System.currentTimeMillis());

        // after creation the key is live
        assertThat(tracker.liveKeysAsOrderedList(), hasItem(key));
        assertThat(tracker.lingererKeysAsOrderedList(), not(hasItem(key)));

        // move it to end‑of‑life
        tracker.endOfLife(key);

        // now it should disappear from live list and appear in lingerer list
        assertThat(tracker.liveKeysAsOrderedList(), not(hasItem(key)));
        assertThat(tracker.lingererKeysAsOrderedList(), hasItem(key));
    }

    @Test
    public void testRemoveStaleComponentsDoesNotRemoveWhenIsComponentStaleIsFalse() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        String key = "staleTest";
        tracker.getOrCreate(key, System.currentTimeMillis());
        tracker.endOfLife(key); // moves to lingerersMap

        // invoke removal with a timestamp far in the future
        tracker.removeStaleComponents(System.currentTimeMillis() + 10_000L);

        // because isComponentStale always returns false, the component must still be present
        assertThat(tracker.lingererKeysAsOrderedList(), hasItem(key));
        assertEquals("Component count should still be 1", 1, tracker.getComponentCount());
    }

    /* --------------------------------------------------------------- */
    /* Edge‑case and exception handling tests                           */
    /* --------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testBuildComponentThrowsWhenBufferSizeIsNonPositive() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        // set an illegal buffer size (CyclicBuffer constructor throws IllegalArgumentException)
        tracker.setBufferSize(0);

        // this call triggers buildComponent which should propagate the IllegalArgumentException
        tracker.getOrCreate("illegalKey", System.currentTimeMillis());
    }

    @Test
    public void testSetBufferSizeNegativeDoesNotThrowImmediately() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        // negative size is accepted by the setter (no validation)
        tracker.setBufferSize(-5);
        assertEquals(-5, tracker.getBufferSize());

        // the exception is only thrown when we actually try to build the component
        try {
            tracker.getOrCreate("negKey", System.currentTimeMillis());
            fail("Expected IllegalArgumentException because buffer size is negative");
        } catch (IllegalArgumentException e) {
            // expected path
        }
    }

    @Test
    public void testComponentCountReflectsLiveAndLingererComponents() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        String liveKey = "live";
        String lingerKey = "linger";

        tracker.getOrCreate(liveKey, System.currentTimeMillis());
        tracker.getOrCreate(lingerKey, System.currentTimeMillis());
        tracker.endOfLife(lingerKey); // moves one to lingerers

        // component count should count both live and lingerer components
        assertEquals("Both live and lingerer components should be counted", 2, tracker.getComponentCount());

        // after removing stale components (which does nothing), count stays the same
        tracker.removeStaleComponents(System.currentTimeMillis() + 1000L);
        assertEquals(2, tracker.getComponentCount());
    }

    @Test
    public void testTimeoutConfigurationIsPropagated() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        long newTimeout = 5_000L;
        tracker.setTimeout(newTimeout);
        assertEquals(newTimeout, tracker.getTimeout());
    }

    @Test
    public void testMaxComponentsConfigurationIsRespected() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        int newMax = 10;
        tracker.setMaxComponents(newMax);
        assertEquals(newMax, tracker.getMaxComponents());

        // create more than max components and verify that the oldest are removed
        for (int i = 0; i < newMax + 5; i++) {
            tracker.getOrCreate("key" + i, System.currentTimeMillis());
        }

        // the tracker should never hold more than newMax components
        assertTrue("Component count must not exceed the configured max", tracker.getComponentCount() <= newMax);
    }

    /* --------------------------------------------------------------- */
    /* Helper methods (none needed – tests use only public/visible API) */
    /* --------------------------------------------------------------- */
}
