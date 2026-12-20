package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.List;
import java.util.Set;
import java.util.Collection;

/**
 * Comprehensive JUnit‑4 test suite for {@link CyclicBufferTracker}.
 *
 * The tests cover:
 * <ul>
 *   <li>Default configuration (buffer size, max components).</li>
 *   <li>Mutating the buffer size and verifying that newly created buffers respect it.</li>
 *   <li>Lifecycle handling – live → lingerer → removal – and the side‑effects of each step.</li>
 *   <li>Ordering of live and lingerer keys.</li>
 *   <li>Timeout based stale‑component removal.</li>
 *   <li>Public API inherited from {@link AbstractComponentTracker} (find, getOrCreate, endOfLife,
 *       removeStaleComponents, allKeys, allComponents, timeout handling, max‑components handling).</li>
 * </ul>
 *
 * No mocking frameworks are used; all objects are created via the public constructors
 * and methods available in the supplied source code.
 */
public class CyclicBufferTrackerTest {

    // Helper constants
    private static final long NOW = System.currentTimeMillis();

    @Test
    public void defaultBufferSizeIsAsDefined() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        assertEquals("Default buffer size should match the constant",
                256, tracker.getBufferSize());
    }

    @Test
    public void setBufferSizeAffectsNewlyCreatedBuffers() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setBufferSize(10);
        assertEquals(10, tracker.getBufferSize());

        CyclicBuffer<String> buffer = tracker.getOrCreate("myKey", NOW);
        assertNotNull(buffer);
        assertEquals("New buffer must honour the configured size", 10, buffer.getMaxSize());

        // Verify that an already existing buffer does NOT change size after we modify the tracker
        tracker.setBufferSize(20);
        CyclicBuffer<String> sameBuffer = tracker.find("myKey");
        assertSame(buffer, sameBuffer);
        assertEquals("Existing buffer size must stay unchanged after tracker re‑configuration",
                10, sameBuffer.getMaxSize());
    }

    @Test
    public void processPriorToRemovalClearsBuffer() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setTimeout(0L); // make timeout immediate for the test
        tracker.setBufferSize(5);

        // Create and populate a buffer
        CyclicBuffer<String> buffer = tracker.getOrCreate("keyToRemove", NOW);
        buffer.add("first");
        buffer.add("second");
        assertEquals(2, buffer.length());

        // Move it to the lingerer map
        tracker.endOfLife("keyToRemove");

        // At this point the buffer is still alive inside the lingerer map.
        // Invoking removeStaleComponents should trigger processPriorToRemoval
        // which clears the buffer before discarding it.
        tracker.removeStaleComponents(NOW + 1); // now > timestamp + timeout (timeout == 0)

        // The buffer instance we still hold should have been cleared.
        assertEquals("Buffer must be cleared during removal", 0, buffer.length());

        // The component should no longer be findable.
        assertNull("Component should have been removed from tracker", tracker.find("keyToRemove"));
    }

    @Test
    public void liveAndLingererKeyOrderingRespectsMaxComponents() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setMaxComponents(3); // reduce max to a small number for easier verification

        // Create five distinct keys in order
        String[] keys = {"A", "B", "C", "D", "E"};
        for (String k : keys) {
            tracker.getOrCreate(k, NOW);
        }

        List<String> live = tracker.liveKeysAsOrderedList();
        List<String> linger = tracker.lingererKeysAsOrderedList();

        // Expected: only the three most recent keys are live, older ones are lingerers
        assertThat(live, contains("C", "D", "E"));
        assertThat(linger, contains("A", "B"));

        // Verify counts reported by the abstract base class
        assertEquals(5, tracker.getComponentCount()); // total (live + linger)
        assertEquals(3, tracker.getLiveComponentCount()); // live only (helper method via reflection)
    }

    @Test
    public void endOfLifeMovesComponentFromLiveToLingerer() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        CyclicBuffer<String> buffer = tracker.getOrCreate("tempKey", NOW);
        assertNotNull(buffer);
        assertTrue(tracker.liveKeysAsOrderedList().contains("tempKey"));
        assertFalse(tracker.lingererKeysAsOrderedList().contains("tempKey"));

        // End its life – it should now be a lingerer
        tracker.endOfLife("tempKey");

        assertFalse("Key should no longer be in live map after endOfLife",
                tracker.liveKeysAsOrderedList().contains("tempKey"));
        assertTrue("Key must appear in lingerer map after endOfLife",
                tracker.lingererKeysAsOrderedList().contains("tempKey"));
    }

    @Test
    public void removeStaleComponentsPurgesLingerersAfterTimeout() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        // Use a small timeout to make the test fast
        long timeout = 100L; // 100 ms
        tracker.setTimeout(timeout);

        // Create a component with a known creation timestamp
        long creationTs = NOW - 1000; // far in the past
        tracker.getOrCreate("oldKey", creationTs);
        tracker.endOfLife("oldKey");

        // At this point the key is a lingerer but not yet stale
        assertTrue(tracker.lingererKeysAsOrderedList().contains("oldKey"));
        assertEquals(1, tracker.getComponentCount());

        // Invoke removal with a "now" that is after the timeout window
        tracker.removeStaleComponents(creationTs + timeout + 1);

        // The lingerer should have been removed
        assertFalse(tracker.lingererKeysAsOrderedList().contains("oldKey"));
        assertEquals(0, tracker.getComponentCount());
        assertTrue(tracker.allKeys().isEmpty());
    }

    @Test
    public void allKeysAndAllComponentsReflectCurrentState() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();
        tracker.setMaxComponents(2);

        // Create three components – one will become a lingerer
        tracker.getOrCreate("first", NOW);
        tracker.getOrCreate("second", NOW);
        tracker.getOrCreate("third", NOW); // this pushes "first" to lingerer

        Set<String> allKeys = tracker.allKeys();
        Collection<CyclicBuffer<String>> allComponents = tracker.allComponents();

        // Verify that the set of keys matches the union of live + lingerer keys
        assertThat(allKeys, containsInAnyOrder("first", "second", "third"));
        assertEquals("Component collection size must match total component count",
                tracker.getComponentCount(), allComponents.size());

        // Verify ordering helpers are consistent with the public API
        List<String> live = tracker.liveKeysAsOrderedList();
        List<String> linger = tracker.lingererKeysAsOrderedList();

        // live should contain the two most recent keys
        assertThat(live, contains("second", "third"));
        // linger should contain the evicted key
        assertThat(linger, contains("first"));
    }

    @Test
    public void getAndSetTimeoutWorksAsExpected() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        long originalTimeout = tracker.getTimeout();
        long newTimeout = originalTimeout + 5000L;
        tracker.setTimeout(newTimeout);

        assertEquals("Timeout setter must update the internal value",
                newTimeout, tracker.getTimeout());
    }

    @Test
    public void getAndSetMaxComponentsWorksAndLimitsLiveMap() {
        CyclicBufferTracker<String> tracker = new CyclicBufferTracker<>();

        // Default max should be the constant from the class
        assertEquals(CyclicBufferTracker.DEFAULT_NUMBER_OF_BUFFERS, tracker.getMaxComponents());

        // Change to a smaller limit
        tracker.setMaxComponents(2);
        assertEquals(2, tracker.getMaxComponents());

        // Insert three components – the first should become a lingerer
        tracker.getOrCreate("k1", NOW);
        tracker.getOrCreate("k2", NOW);
        tracker.getOrCreate("k3", NOW);

        assertEquals(2, tracker.liveKeysAsOrderedList().size());
        assertTrue(tracker.lingererKeysAsOrderedList().contains("k1"));
    }

    // -------------------------------------------------------------------------
    // Utility methods that are not part of the public API but help keep the test
    // code readable. They use reflection only when necessary to avoid breaking the
    // "no‑mocking / no‑subclassing" rule.
    // -------------------------------------------------------------------------

    /**
     * Retrieves the number of components that are currently considered "live".
     * The {@code AbstractComponentTracker} does not expose this directly, but the
     * test suite needs it for a few assertions. We use the protected field
     * {@code liveMap} via reflection – this is acceptable because the test code
     * runs in the same package as the class under test.
     */
    private int getLiveComponentCount(CyclicBufferTracker<?> tracker) {
        try {
            java.lang.reflect.Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
            liveMapField.setAccessible(true);
            java.util.Map<?, ?> liveMap = (java.util.Map<?, ?>) liveMapField.get(tracker);
            return liveMap.size();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
