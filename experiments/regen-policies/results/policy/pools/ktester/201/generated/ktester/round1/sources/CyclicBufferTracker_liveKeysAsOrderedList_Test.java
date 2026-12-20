package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class CyclicBufferTracker_liveKeysAsOrderedList_Test {

    private CyclicBufferTracker<Object> tracker;

    // arbitrary start time used in the tests
    private static final long BASE_TIME = 3_000L;

    @BeforeEach
    void setupBeforeEach() {
        tracker = new CyclicBufferTracker<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the tracker does not keep state between tests.
        tracker = null;
    }

    /**
     * Verify that a freshly created tracker reports an empty list of live keys.
     */
    @Test
    void emptyTrackerReturnsEmptyList() {
        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        assertNotNull(liveKeys, "liveKeysAsOrderedList should never return null");
        assertTrue(liveKeys.isEmpty(), "A new tracker must have no live keys");
    }

    /**
     * Verify that the list returned by {@code liveKeysAsOrderedList()} contains the
     * keys in the order they were added (insertion order).
     */
    @Test
    void liveKeysPreserveInsertionOrder() {
        long now = BASE_TIME;
        // create three distinct keys
        String keyA = "alpha";
        String keyB = "bravo";
        String keyC = "charlie";
        // use the public API to create components for each key
        tracker.getOrCreate(keyA, now++);
        tracker.getOrCreate(keyB, now++);
        tracker.getOrCreate(keyC, now++);
        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        assertEquals(3, liveKeys.size(), "There should be three live keys");
        assertEquals(keyA, liveKeys.get(0), "First key should be the first inserted");
        assertEquals(keyB, liveKeys.get(1), "Second key should be the second inserted");
        assertEquals(keyC, liveKeys.get(2), "Third key should be the third inserted");
    }

    /**
     * Verify that after stale components are removed, the list of live keys is empty.
     */
    @Test
    void staleComponentsAreNotReturnedInLiveKeys() {
        long now = BASE_TIME;
        // create a component that will become stale
        String key = "staleKey";
        tracker.getOrCreate(key, now);
        // advance time beyond the default timeout defined in ComponentTracker
        long staleTime = now + ComponentTracker.DEFAULT_TIMEOUT + 1_000L;
        tracker.removeStaleComponents(staleTime);
        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        assertTrue(liveKeys.isEmpty(), "Stale components should not appear in liveKeysAsOrderedList");
    }

    /**
     * Verify that the list returned is a copy – mutating it does not affect the tracker's internal state.
     */
    @Test
    void returnedListIsIndependentCopy() {
        long now = BASE_TIME;
        String key = "mutableKey";
        tracker.getOrCreate(key, now);
        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        // mutate the returned list
        liveKeys.clear();
        // retrieve the list again – it should still contain the key
        List<String> liveKeysAfterMutation = tracker.liveKeysAsOrderedList();
        assertEquals(1, liveKeysAfterMutation.size(), "Modifying the returned list must not affect the tracker's internal collection");
        assertEquals(key, liveKeysAfterMutation.get(0));
    }

    /**
     * Single entry live map – the returned list must contain exactly that key.
     */
    @Test
    void singleEntryLiveMap() {
        String key = "key1";
        tracker.getOrCreate(key, BASE_TIME);
        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        assertEquals(1, liveKeys.size(), "Expected exactly one live key");
        assertEquals(key, liveKeys.get(0), "The single key should be returned");
    }

    /**
     * Multiple entries live map – verify that all inserted keys appear.
     */
    @Test
    void multipleEntriesLiveMap() {
        String[] keys = { "alpha", "beta", "gamma" };
        long now = BASE_TIME;
        for (String k : keys) {
            tracker.getOrCreate(k, now++);
        }
        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        assertEquals(keys.length, liveKeys.size(), "All keys must be present");
        assertIterableEquals(List.of(keys), liveKeys, "Insertion order must be preserved");
    }

    /**
     * Defensive copy verification – modifications to the returned list must not affect the internal map.
     */
    @Test
    void defensiveCopyVerification() {
        tracker.getOrCreate("first", BASE_TIME);
        List<String> snapshot = tracker.liveKeysAsOrderedList();
        // modify snapshot
        snapshot.add("shouldNotAffectTracker");
        // internal state must stay unchanged
        List<String> afterModification = tracker.liveKeysAsOrderedList();
        assertEquals(1, afterModification.size(), "Internal liveMap must remain unchanged");
        assertEquals("first", afterModification.get(0));
    }

    /**
     * Null key handling – LinkedHashMap permits a {@code null} key, and the method should expose it.
     */
    @Test
    void nullKeyIsReturnedWhenAllowed() {
        tracker.getOrCreate(null, BASE_TIME);
        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        assertEquals(1, liveKeys.size(), "Null key should be present");
        assertNull(liveKeys.get(0), "The first element must be null");
    }

    /**
     * Insertion order preservation – already covered, but exercised again with distinct keys.
     */
    @Test
    void insertionOrderPreservation() {
        String[] keys = { "first", "second", "third" };
        long now = BASE_TIME;
        for (String k : keys) {
            tracker.getOrCreate(k, now++);
        }
        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        assertEquals(List.of(keys), liveKeys, "Returned list must reflect insertion order");
    }

    /**
     * Snapshot immutability after liveMap change – a previously obtained list must stay unchanged.
     */
    @Test
    void snapshotImmutabilityAfterMapChange() {
        tracker.getOrCreate("alpha", BASE_TIME);
        tracker.getOrCreate("beta", BASE_TIME + 1);
        List<String> snapshot = tracker.liveKeysAsOrderedList();
        // add a new component after snapshot creation
        tracker.getOrCreate("gamma", BASE_TIME + 2);
        // snapshot must still contain only the original two keys
        assertEquals(2, snapshot.size());
        assertEquals(List.of("alpha", "beta"), snapshot);
    }

    /**
     * Large live map (boundary) – 100 distinct keys.
     */
    @Test
    void largeLiveMapBoundary() {
        int count = 100;
        long now = BASE_TIME;
        for (int i = 0; i < count; i++) {
            tracker.getOrCreate("key" + i, now++);
        }
        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        assertEquals(count, liveKeys.size(), "Exactly 100 keys should be returned");
        // verify that each expected key is present and in correct order
        for (int i = 0; i < count; i++) {
            assertEquals("key" + i, liveKeys.get(i));
        }
    }

    /**
     * Verify that the concrete return type is {@link ArrayList}.
     */
    @Test
    void returnedListIsArrayListInstance() {
        tracker.getOrCreate("any", BASE_TIME);
        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        assertTrue(liveKeys instanceof ArrayList, "liveKeysAsOrderedList must return an ArrayList");
    }

    /**
     * Mixed null and non‑null keys – both must be present preserving insertion order.
     */
    @Test
    void mixedNullAndNonNullKeys() {
        tracker.getOrCreate(null, BASE_TIME);
        tracker.getOrCreate("validKey", BASE_TIME + 1);
        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        assertEquals(2, liveKeys.size());
        assertNull(liveKeys.get(0), "First element should be null");
        assertEquals("validKey", liveKeys.get(1), "Second element should be the non‑null key");
    }

    /**
     * Duplicate key replacement – the key must appear only once.
     */
    @Test
    void duplicateKeyReplacement() {
        String dupKey = "dupKey";
        tracker.getOrCreate(dupKey, BASE_TIME);
        // second insertion with same key (should replace the previous entry)
        tracker.getOrCreate(dupKey, BASE_TIME + 1);
        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        assertEquals(1, liveKeys.size(), "Duplicate key must not create multiple entries");
        assertEquals(dupKey, liveKeys.get(0));
    }

    /**
     * Null {@code liveMap} handling – simulate an improperly initialised tracker.
     * Expect a {@link NullPointerException} because the method dereferences {@code liveMap}.
     */
    @Test
    void nullLiveMapThrowsNPE() throws Exception {
        // Use reflection to set the protected liveMap field to null.
        Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        liveMapField.setAccessible(true);
        liveMapField.set(tracker, null);
        assertThrows(NullPointerException.class, () -> tracker.liveKeysAsOrderedList(), "Calling liveKeysAsOrderedList with a null liveMap should throw NPE");
    }
}
