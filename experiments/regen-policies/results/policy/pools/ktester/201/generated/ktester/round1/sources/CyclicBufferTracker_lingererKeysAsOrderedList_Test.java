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

    private static final String KEY = "testKey";

    private CyclicBufferTracker<Object> tracker;

    private long now;

    /**
     * A custom {@link LinkedHashMap} that can be instructed to throw a
     * {@link ConcurrentModificationException} when its iterator is used after a
     * structural modification has occurred.
     */
    private static class CmeThrowingMap extends LinkedHashMap<String, Object> {

        private volatile boolean modified = false;

        void markModified() {
            this.modified = true;
        }

        @Override
        public Set<String> keySet() {
            Set<String> original = super.keySet();
            return new AbstractSet<String>() {

                @Override
                public Iterator<String> iterator() {
                    Iterator<String> it = original.iterator();
                    return new Iterator<String>() {

                        @Override
                        public boolean hasNext() {
                            return it.hasNext();
                        }

                        @Override
                        public String next() {
                            if (modified) {
                                throw new ConcurrentModificationException("Simulated concurrent modification");
                            }
                            return it.next();
                        }

                        @Override
                        public void remove() {
                            it.remove();
                        }
                    };
                }

                @Override
                public int size() {
                    return original.size();
                }
            };
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        tracker = new CyclicBufferTracker<>();
        // arbitrary start time
        now = 1_000L;
    }

    @Test
    void lingererKeysAsOrderedList_isEmptyWhenNoLingerers() {
        // No component has been ended yet → no lingerers.
        List<String> lingererKeys = tracker.lingererKeysAsOrderedList();
        assertNotNull(lingererKeys, "The returned list must never be null");
        assertTrue(lingererKeys.isEmpty(), "Lingerer list should be empty when no components have been ended");
    }

    @Test
    void lingererKeysAsOrderedList_containsKeyAfterEndOfLife() {
        // Create a component and then end its life – it should appear in the lingerers map.
        CyclicBuffer<Object> buffer = tracker.getOrCreate(KEY, 1_000L);
        assertNotNull(buffer, "Component should be created");
        // Move the component to the lingerers map.
        tracker.endOfLife(KEY);
        List<String> lingererKeys = tracker.lingererKeysAsOrderedList();
        assertEquals(1, lingererKeys.size(), "Exactly one lingerer should be present");
        assertEquals(KEY, lingererKeys.get(0), "The lingerer key should match the one that was ended");
    }

    @Test
    void lingererKeysAsOrderedList_isEmptyAfterLingerTimeoutExpires() {
        // Create and end a component so it becomes a lingerer.
        tracker.getOrCreate(KEY, 1_000L);
        tracker.endOfLife(KEY);
        // Verify it is present before timeout.
        assertFalse(tracker.lingererKeysAsOrderedList().isEmpty(), "Lingerer list should contain the key before timeout");
        // Advance time beyond the lingering timeout and purge stale components.
        long afterTimeout = 1_000L + CyclicBufferTracker.LINGERING_TIMEOUT + 1;
        tracker.removeStaleComponents(afterTimeout);
        List<String> lingererKeys = tracker.lingererKeysAsOrderedList();
        assertTrue(lingererKeys.isEmpty(), "Lingerer list should be empty after the lingering timeout has elapsed and stale components removed");
    }

    /**
     * Directly injects a {@link LinkedHashMap} into the {@code lingerersMap}
     * field of {@link AbstractComponentTracker}. The map's values are irrelevant
     * for the tests – only the keys matter.
     */
    @SuppressWarnings("unchecked")
    private void injectLingerersMap(LinkedHashMap<String, Object> map) throws Exception {
        Field f = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
        f.setAccessible(true);
        f.set(tracker, map);
    }

    @Test
    void lingererKeysAsOrderedList_singleKeyInMap() throws Exception {
        LinkedHashMap<String, Object> map = new LinkedHashMap<>();
        map.put("key1", null);
        injectLingerersMap(map);
        List<String> keys = tracker.lingererKeysAsOrderedList();
        assertEquals(Collections.singletonList("key1"), keys, "The list must contain exactly the inserted single key");
    }

    @Test
    void lingererKeysAsOrderedList_multipleKeysPreserveInsertionOrder() throws Exception {
        LinkedHashMap<String, Object> map = new LinkedHashMap<>();
        map.put("first", null);
        map.put("second", null);
        map.put("third", null);
        injectLingerersMap(map);
        List<String> keys = tracker.lingererKeysAsOrderedList();
        assertEquals(Arrays.asList("first", "second", "third"), keys, "Insertion order must be preserved");
    }

    @Test
    void lingererKeysAsOrderedList_returnedListIsCopy() throws Exception {
        LinkedHashMap<String, Object> map = new LinkedHashMap<>();
        map.put("alpha", null);
        map.put("beta", null);
        injectLingerersMap(map);
        List<String> firstCall = tracker.lingererKeysAsOrderedList();
        // Mutate the returned list
        firstCall.remove("alpha");
        // A second call must still see both keys
        List<String> secondCall = tracker.lingererKeysAsOrderedList();
        assertEquals(Arrays.asList("alpha", "beta"), secondCall, "Subsequent calls must reflect the unchanged internal map");
    }

    @Test
    void lingererKeysAsOrderedList_handlesNullKeyIfAllowed() throws Exception {
        LinkedHashMap<String, Object> map = new LinkedHashMap<>();
        map.put(null, null);
        map.put("valid", null);
        injectLingerersMap(map);
        List<String> keys = tracker.lingererKeysAsOrderedList();
        assertEquals(Arrays.asList(null, "valid"), keys, "Null key should be present and preserve its insertion position");
    }

    @Test
    void lingererKeysAsOrderedList_snapshotIsUnaffectedByLaterModifications() throws Exception {
        LinkedHashMap<String, Object> map = new LinkedHashMap<>();
        map.put("c1", null);
        map.put("c2", null);
        injectLingerersMap(map);
        List<String> snapshot = tracker.lingererKeysAsOrderedList();
        // Modify the underlying map after the snapshot was taken
        map.put("c3", null);
        assertEquals(Arrays.asList("c1", "c2"), snapshot, "The snapshot must not reflect modifications performed after the call");
    }

    @Test
    void lingererKeysAsOrderedList_keyRemovalReflectedInResult() throws Exception {
        LinkedHashMap<String, Object> map = new LinkedHashMap<>();
        map.put("a", null);
        map.put("b", null);
        map.put("c", null);
        map.remove("b");
        injectLingerersMap(map);
        List<String> keys = tracker.lingererKeysAsOrderedList();
        assertEquals(Arrays.asList("a", "c"), keys, "Removed keys must not appear in the returned list");
    }

    @Test
    void lingererKeysAsOrderedList_reinsertionUpdatesOrder() throws Exception {
        LinkedHashMap<String, Object> map = new LinkedHashMap<>();
        map.put("x", null);
        map.put("y", null);
        map.remove("x");
        // re‑add
        map.put("x", null);
        injectLingerersMap(map);
        List<String> keys = tracker.lingererKeysAsOrderedList();
        assertEquals(Arrays.asList("y", "x"), keys, "Re‑added key must appear at the end, reflecting the new insertion order");
    }

    @Test
    void lingererKeysAsOrderedList_largeNumberOfKeysPreservesOrder() throws Exception {
        LinkedHashMap<String, Object> map = new LinkedHashMap<>();
        List<String> expected = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            String k = String.valueOf(i);
            map.put(k, null);
            expected.add(k);
        }
        injectLingerersMap(map);
        List<String> keys = tracker.lingererKeysAsOrderedList();
        assertEquals(expected, keys, "All 100 keys must be returned in the exact insertion order");
    }

    @Test
    void lingererKeysAsOrderedList_handlesEmptyAndWhitespaceKeys() throws Exception {
        LinkedHashMap<String, Object> map = new LinkedHashMap<>();
        map.put("", null);
        map.put(" ", null);
        map.put("\t", null);
        injectLingerersMap(map);
        List<String> keys = tracker.lingererKeysAsOrderedList();
        assertEquals(Arrays.asList("", " ", "\t"), keys, "Empty and whitespace strings must be treated like normal keys");
    }

    @Test
    void lingererKeysAsOrderedList_returnsConcreteArrayListInstance() throws Exception {
        LinkedHashMap<String, Object> map = new LinkedHashMap<>();
        map.put("any", null);
        injectLingerersMap(map);
        List<String> keys = tracker.lingererKeysAsOrderedList();
        assertTrue(keys instanceof ArrayList, "Method must return a fresh java.util.ArrayList instance");
    }

    @Test
    void lingererKeysAsOrderedList_nullLingerersMapThrowsNPE() throws Exception {
        // Force the internal map to null via reflection
        Field f = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
        f.setAccessible(true);
        f.set(tracker, null);
        assertThrows(NullPointerException.class, () -> tracker.lingererKeysAsOrderedList(), "Calling the method with a null internal map must throw NPE");
    }

    @Test
    void lingererKeysAsOrderedList_concurrentModificationDuringIterationThrowsCME() throws Exception {
        CmeThrowingMap map = new CmeThrowingMap();
        map.put("one", null);
        map.put("two", null);
        injectLingerersMap(map);
        // Mark the map as having been modified *before* the iterator is used.
        map.markModified();
        assertThrows(ConcurrentModificationException.class, () -> tracker.lingererKeysAsOrderedList(), "A concurrent modification during iteration should result in CME");
    }
}