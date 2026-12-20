package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class CyclicBufferTracker_lingererKeysAsOrderedList_Test {

    private CyclicBufferTracker<Object> tracker;

    private static final String KEY1 = "first";

    private static final String KEY2 = "second";

    @BeforeEach
    void setupBeforeEach() {
        tracker = new CyclicBufferTracker<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the tracker is cleared between tests
        tracker = null;
    }

    /**
     * Inserts a key into the internal {@code lingerersMap} with a {@code null}
     * value. The value type is irrelevant for {@code lingererKeysAsOrderedList()}
     * because the method only works with {@code keySet()}.
     */
    private void putLingerer(String key) throws Exception {
        Map<String, ?> map = getLingerersMap();
        // The map is a LinkedHashMap; we can safely cast to raw Map for mutation.
        ((Map<String, Object>) map).put(key, null);
    }

    /**
     * Removes a key from the internal {@code lingerersMap}.
     */
    private void removeLingerer(String key) throws Exception {
        Map<String, ?> map = getLingerersMap();
        ((Map<String, Object>) map).remove(key);
    }

    /**
     * Sets the internal {@code lingerersMap} field to {@code null}. Used to
     * verify the NPE behaviour.
     */
    private void nullifyLingerersMap() throws Exception {
        Field field = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
        field.setAccessible(true);
        field.set(tracker, null);
    }

    @Test
    void lingererKeysEmptyWhenNoComponentEnded() {
        // No component has been ended – lingerer map must be empty
        List<String> lingererKeys = tracker.lingererKeysAsOrderedList();
        assertNotNull(lingererKeys, "List should never be null");
        assertTrue(lingererKeys.isEmpty(), "Lingerer keys list should be empty");
    }

    @Test
    void lingererKeysContainKeyAfterEndOfLife() {
        long now = 3000L;
        // Create a component and move it to the lingerer map
        CyclicBuffer<Object> cb = tracker.getOrCreate(KEY1, now);
        assertNotNull(cb, "Component should be created");
        tracker.endOfLife(KEY1);
        // Verify that the lingerer list contains the key
        List<String> lingererKeys = tracker.lingererKeysAsOrderedList();
        assertEquals(1, lingererKeys.size(), "Exactly one lingerer key expected");
        assertEquals(KEY1, lingererKeys.get(0), "Lingerer key should match the ended component");
    }

    @Test
    void lingererKeysMaintainInsertionOrder() {
        long now = 4000L;
        // Create two components
        tracker.getOrCreate(KEY1, now++);
        tracker.getOrCreate(KEY2, now++);
        // End them in the order they were created
        tracker.endOfLife(KEY1);
        tracker.endOfLife(KEY2);
        // The list should preserve insertion order (LinkedHashMap semantics)
        List<String> lingererKeys = tracker.lingererKeysAsOrderedList();
        assertEquals(2, lingererKeys.size(), "Two lingerer keys expected");
        assertEquals(KEY1, lingererKeys.get(0), "First key should be first in the list");
        assertEquals(KEY2, lingererKeys.get(1), "Second key should be second in the list");
    }

    @Test
    void lingererKeysAreRemovedAfterLingerTimeout() {
        long now = 5000L;
        // Create a component and end its life
        tracker.getOrCreate(KEY1, now);
        tracker.endOfLife(KEY1);
        // Verify it is present immediately after endOfLife
        List<String> beforeRemoval = tracker.lingererKeysAsOrderedList();
        assertEquals(1, beforeRemoval.size(), "Lingerer key should be present before timeout");
        // Advance time beyond the lingering timeout and trigger stale removal
        now += CyclicBufferTracker.LINGERING_TIMEOUT + 10;
        tracker.removeStaleComponents(now);
        // After removal the lingerer list must be empty
        List<String> afterRemoval = tracker.lingererKeysAsOrderedList();
        assertTrue(afterRemoval.isEmpty(), "Lingerer keys should be cleared after timeout");
    }

    /**
     * Retrieves the internal {@code lingerersMap} from the superclass
     * {@link AbstractComponentTracker}. The map is returned as a raw {@link Map}
     * because the generic type of the values is not needed for the tests.
     */
    @SuppressWarnings("unchecked")
    private Map<String, ?> getLingerersMap() throws Exception {
        Field field = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
        field.setAccessible(true);
        return (Map<String, ?>) field.get(tracker);
    }

    @Test
    void emptyLingerersMap_returnsEmptyList() throws Exception {
        // Ensure the map is empty (it is by default)
        Map<String, ?> map = getLingerersMap();
        assertTrue(map.isEmpty(), "Pre‑condition: lingerersMap should be empty");
        List<String> result = tracker.lingererKeysAsOrderedList();
        assertNotNull(result, "Result list must never be null");
        assertTrue(result.isEmpty(), "Result list should be empty when lingerersMap is empty");
    }

    @Test
    void singleKeyInLingerersMap_returnsListWithThatKey() throws Exception {
        putLingerer("key1");
        List<String> result = tracker.lingererKeysAsOrderedList();
        assertEquals(1, result.size(), "Exactly one key expected");
        assertEquals("key1", result.get(0), "The returned key should match the inserted key");
    }

    @Test
    void multipleKeysPreserveInsertionOrder() throws Exception {
        putLingerer("first");
        putLingerer("second");
        putLingerer("third");
        List<String> result = tracker.lingererKeysAsOrderedList();
        assertEquals(Arrays.asList("first", "second", "third"), result, "Keys must be returned in insertion order");
    }

    @Test
    void returnedListIsDefensiveCopy() throws Exception {
        putLingerer("initial");
        List<String> snapshot = tracker.lingererKeysAsOrderedList();
        assertEquals(1, snapshot.size());
        // Mutate the underlying map after the snapshot was taken
        putLingerer("newKey");
        // The previously obtained list must stay unchanged
        assertEquals(1, snapshot.size(), "Snapshot list size must remain unchanged");
        assertEquals("initial", snapshot.get(0), "Snapshot content must remain unchanged");
    }

    @Test
    void returnedListIsMutableAndDoesNotAffectMap() throws Exception {
        putLingerer("alpha");
        putLingerer("beta");
        List<String> result = tracker.lingererKeysAsOrderedList();
        // The list returned by the method is an ArrayList, so we can modify it
        result.add("gamma");
        assertEquals(3, result.size(), "Returned list should be mutable");
        // Verify that the internal map has NOT been altered
        Map<String, ?> map = getLingerersMap();
        assertEquals(2, map.size(), "Internal lingerersMap must stay unchanged after modifying the returned list");
        assertFalse(map.containsKey("gamma"), "Map must not contain the newly added key");
    }

    @Test
    void nullKeyHandling_whenMapPermitsNullKey() throws Exception {
        // LinkedHashMap allows a single null key
        putLingerer(null);
        List<String> result = tracker.lingererKeysAsOrderedList();
        assertEquals(1, result.size(), "List should contain exactly one element");
        assertNull(result.get(0), "The element should be null");
    }

    @Test
    void removalOfKeyReflectsInReturnedList() throws Exception {
        putLingerer("alpha");
        putLingerer("beta");
        // Remove "alpha" directly from the map
        removeLingerer("alpha");
        List<String> result = tracker.lingererKeysAsOrderedList();
        assertEquals(1, result.size(), "Only one key should remain after removal");
        assertEquals("beta", result.get(0), "Remaining key should be 'beta'");
    }

    @Test
    void nullLingerersMap_throwsNullPointerException() throws Exception {
        nullifyLingerersMap();
        assertThrows(NullPointerException.class, () -> tracker.lingererKeysAsOrderedList(), "Calling lingererKeysAsOrderedList() with a null lingerersMap should throw NPE");
    }
}
