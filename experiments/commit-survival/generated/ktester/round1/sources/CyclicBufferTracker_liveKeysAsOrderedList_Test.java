package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CyclicBufferTracker_liveKeysAsOrderedList_Test {

    private CyclicBufferTracker<Object> tracker;

    // arbitrary start time for all tests
    private static final long BASE_TIME = 3_000L;

    @BeforeEach
    void setupBeforeEach() {
        tracker = new CyclicBufferTracker<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the tracker to help GC and to make the intent clear
        tracker = null;
    }

    @Test
    void liveKeysEmptyOnFreshTracker() {
        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        assertNotNull(liveKeys, "liveKeysAsOrderedList should never return null");
        assertTrue(liveKeys.isEmpty(), "A newly created tracker must have no live keys");
    }

    @Test
    void liveKeysContainSingleKeyAfterCreation() {
        String key = "first";
        long now = BASE_TIME;
        CyclicBuffer<Object> cb = tracker.getOrCreate(key, now);
        assertNotNull(cb, "Component should be created for the key");
        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        assertEquals(1, liveKeys.size(), "Exactly one live key expected");
        assertEquals(key, liveKeys.get(0), "The live key should be the one that was added");
    }

    @Test
    void liveKeysPreserveInsertionOrder() {
        String key1 = "alpha";
        String key2 = "beta";
        String key3 = "gamma";
        long now = BASE_TIME;
        tracker.getOrCreate(key1, now++);
        tracker.getOrCreate(key2, now++);
        tracker.getOrCreate(key3, now++);
        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        assertEquals(3, liveKeys.size(), "Three live keys expected");
        assertEquals(key1, liveKeys.get(0), "First key should be 'alpha'");
        assertEquals(key2, liveKeys.get(1), "Second key should be 'beta'");
        assertEquals(key3, liveKeys.get(2), "Third key should be 'gamma'");
    }

    @Test
    void liveKeysBecomeEmptyAfterStaleRemoval() {
        String key = "staleKey";
        long now = BASE_TIME;
        tracker.getOrCreate(key, now);
        // advance time beyond the default timeout so the component becomes stale
        now += ComponentTracker.DEFAULT_TIMEOUT + 1_000L;
        tracker.removeStaleComponents(now);
        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        assertTrue(liveKeys.isEmpty(), "Live keys list should be empty after stale removal");
        assertEquals(0, tracker.getComponentCount(), "Component count must be zero after removal");
    }

    @Test
    void liveKeysRemainDuringLingerPeriodAfterEndOfLife() {
        String key = "lingerKey";
        long now = BASE_TIME;
        tracker.getOrCreate(key, now);
        // mark the component as ended of life – it moves to the lingering map
        tracker.endOfLife(key);
        // still within the lingering timeout, the key should appear in the live list
        List<String> liveKeysDuringLinger = tracker.liveKeysAsOrderedList();
        assertEquals(1, liveKeysDuringLinger.size(), "Key should still be reported as live during linger period");
        assertEquals(key, liveKeysDuringLinger.get(0));
        // advance time past the lingering timeout
        now += CyclicBufferTracker.LINGERING_TIMEOUT + 10L;
        tracker.removeStaleComponents(now);
        List<String> liveKeysAfterLinger = tracker.liveKeysAsOrderedList();
        assertTrue(liveKeysAfterLinger.isEmpty(), "Live keys list should be empty after linger timeout");
        assertEquals(0, tracker.getComponentCount(), "Component count must be zero after linger cleanup");
    }

    @Test
    void liveKeysDefensiveCopy() {
        // Arrange – add two keys
        tracker.getOrCreate("x", BASE_TIME);
        tracker.getOrCreate("y", BASE_TIME + 1);
        // Act – obtain the list and mutate it
        List<String> returned = tracker.liveKeysAsOrderedList();
        assertEquals(2, returned.size(), "Pre‑condition: list should contain two keys");
        // mutate the returned list
        returned.remove("x");
        // Assert – the internal liveMap must remain unchanged
        List<String> afterMutation = tracker.liveKeysAsOrderedList();
        assertEquals(2, afterMutation.size(), "Internal liveMap must not be affected by external mutation");
        assertTrue(afterMutation.containsAll(Arrays.asList("x", "y")), "Both 'x' and 'y' must still be present after external list modification");
    }

    @Test
    void liveKeysReflectRemovalAndReadditionOrder() throws Exception {
        // Arrange – directly populate the liveMap via reflection for precise control
        Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        liveMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        LinkedHashMap<String, Object> liveMap = (LinkedHashMap<String, Object>) liveMapField.get(tracker);
        // Insert "a" then "b"
        // value is irrelevant for order testing
        Object dummyEntry = new Object();
        liveMap.put("a", dummyEntry);
        liveMap.put("b", dummyEntry);
        // Verify initial order
        List<String> initial = tracker.liveKeysAsOrderedList();
        assertEquals(Arrays.asList("a", "b"), initial, "Initial insertion order must be preserved");
        // Remove "a"
        liveMap.remove("a");
        // Re‑add "a" (should now be the last entry)
        liveMap.put("a", dummyEntry);
        // Act – fetch the list after removal & re‑addition
        List<String> after = tracker.liveKeysAsOrderedList();
        // Assert – order must be ["b", "a"]
        assertEquals(Arrays.asList("b", "a"), after, "After removal of 'a' and re‑addition, order must reflect latest insertion sequence");
    }

    @Test
    void liveKeysThrowsNullPointerExceptionWhenLiveMapIsNull() throws Exception {
        // Arrange – set the internal liveMap field to null via reflection
        Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        liveMapField.setAccessible(true);
        liveMapField.set(tracker, null);
        // Act & Assert – NPE is expected when the method tries to access liveMap.keySet()
        assertThrows(NullPointerException.class, () -> tracker.liveKeysAsOrderedList(), "When liveMap is null, liveKeysAsOrderedList() should throw NullPointerException");
    }

    @Test
    void liveKeysThrowsConcurrentModificationExceptionWhenMapIsModifiedDuringIteration() throws Exception {
        // Arrange – create a mock Map that throws CME when its keySet iterator is used
        @SuppressWarnings("unchecked")
        Map<String, Object> mockMap = mock(Map.class);
        Set<String> throwingSet = mock(Set.class);
        when(mockMap.keySet()).thenReturn(throwingSet);
        // The iterator() call will throw CME
        when(throwingSet.iterator()).thenThrow(new ConcurrentModificationException("simulated concurrent modification"));
        // Inject the mock map into the tracker
        Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        liveMapField.setAccessible(true);
        liveMapField.set(tracker, mockMap);
        // Act & Assert – the method should propagate the CME
        assertThrows(ConcurrentModificationException.class, () -> tracker.liveKeysAsOrderedList(), "Concurrent modification of liveMap during iteration must result in ConcurrentModificationException");
    }
}
