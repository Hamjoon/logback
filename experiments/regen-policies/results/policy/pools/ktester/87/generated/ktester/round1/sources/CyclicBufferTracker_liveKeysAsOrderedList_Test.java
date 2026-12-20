package ch.qos.logback.core.spi;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CyclicBufferTracker_liveKeysAsOrderedList_Test {

    private CyclicBufferTracker<Object> tracker;

    private static final String KEY_A = "a";

    private static final String KEY_B = "b";

    /* --------------------------------------------------------------------- *
     *  Helper class to carry test case data                                 *
     * --------------------------------------------------------------------- */
    private static class TestCase {

        final String description;

        final List<String> keysToInsert;

        final List<String> expectedResult;

        TestCase(String description, List<String> keysToInsert, List<String> expectedResult) {
            this.description = description;
            this.keysToInsert = keysToInsert;
            this.expectedResult = expectedResult;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh tracker for each test to avoid cross‑test contamination
        tracker = new CyclicBufferTracker<>();
    }

    /**
     * Provides test data for normal (non‑exceptional) scenarios.
     * Each element is a {@code TestCase} containing:
     *   - a description,
     *   - a list of keys to be inserted into the internal liveMap,
     *   - the expected list returned by {@code liveKeysAsOrderedList()}.
     */
    private static Stream<TestCase> normalCasesProvider() {
        return Stream.of(new TestCase("empty map", Collections.emptyList(), Collections.emptyList()), new TestCase("single entry", Collections.singletonList("key1"), Collections.singletonList("key1")), new TestCase("multiple entries (insertion order preserved)", Arrays.asList("alpha", "beta", "gamma"), Arrays.asList("alpha", "beta", "gamma")), new TestCase("null key together with regular key", Arrays.asList(null, "nullKey"), Arrays.asList(null, "nullKey")));
    }

    @Test
    void liveKeysIsEmptyWhenTrackerIsNew() {
        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        assertNotNull(liveKeys, "liveKeys list should never be null");
        assertTrue(liveKeys.isEmpty(), "liveKeys should be empty for a new tracker");
    }

    @Test
    void liveKeysReflectAddedComponentsInInsertionOrder() {
        long now = 1000L;
        CyclicBuffer<Object> cbA = tracker.getOrCreate(KEY_A, now);
        assertNotNull(cbA);
        now += 10;
        CyclicBuffer<Object> cbB = tracker.getOrCreate(KEY_B, now);
        assertNotNull(cbB);
        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        assertEquals(2, liveKeys.size(), "There should be two live keys");
        assertEquals(KEY_A, liveKeys.get(0), "First key should be the first inserted");
        assertEquals(KEY_B, liveKeys.get(1), "Second key should be the second inserted");
    }

    @Test
    void liveKeysDoesNotIncludeStaleComponentsAfterRemoval() {
        long now = 2000L;
        tracker.getOrCreate(KEY_A, now);
        // make the component stale
        now += CyclicBufferTracker.DEFAULT_TIMEOUT + 1;
        tracker.removeStaleComponents(now);
        List<String> liveKeys = tracker.liveKeysAsOrderedList();
        assertTrue(liveKeys.isEmpty(), "Stale component should have been removed");
        assertEquals(0, tracker.getComponentCount(), "Component count must be zero after stale removal");
    }

    @Test
    void liveKeysReturnsACopyNotTheInternalList() {
        long now = 3000L;
        tracker.getOrCreate(KEY_A, now);
        List<String> firstCall = tracker.liveKeysAsOrderedList();
        assertEquals(1, firstCall.size());
        // mutate the returned list
        firstCall.clear();
        // tracker must remain unchanged
        List<String> secondCall = tracker.liveKeysAsOrderedList();
        assertEquals(1, secondCall.size(), "Internal live keys must remain unchanged after external list mutation");
        assertEquals(KEY_A, secondCall.get(0));
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("normalCasesProvider")
    void liveKeysAsOrderedList_normalScenarios(TestCase tc) throws Exception {
        // -----------------------------------------------------------------
        // given – populate the internal liveMap according to the test case
        // -----------------------------------------------------------------
        Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        liveMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Object> liveMap = (Map<String, Object>) liveMapField.get(tracker);
        liveMap.clear();
        for (String key : tc.keysToInsert) {
            if (key == null) {
                // Insert a dummy object for the null key
                liveMap.put(null, new Object());
            } else {
                // Use the public API – it creates a proper Entry internally.
                tracker.getOrCreate(key, System.currentTimeMillis());
            }
        }
        // -----------------------------------------------------------------
        // when
        // -----------------------------------------------------------------
        List<String> result = tracker.liveKeysAsOrderedList();
        // -----------------------------------------------------------------
        // then
        // -----------------------------------------------------------------
        assertEquals(tc.expectedResult.size(), result.size(), "Result size should match expected size for case: " + tc.description);
        assertEquals(tc.expectedResult, result, "Returned list does not match expected for case: " + tc.description);
    }

    @Test
    void liveKeysAsOrderedList_throwsNPE_whenLiveMapIsNull() throws Exception {
        // given – set the internal liveMap field to null via reflection
        Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        liveMapField.setAccessible(true);
        liveMapField.set(tracker, null);
        // when / then
        assertThrows(NullPointerException.class, () -> tracker.liveKeysAsOrderedList(), "Calling liveKeysAsOrderedList() with a null liveMap should throw NPE");
    }

    @Test
    void liveKeysAsOrderedList_throwsNPE_whenKeySetIsNull() throws Exception {
        // given – replace liveMap with a custom Map whose keySet() returns null
        Map<String, Object> badMap = new LinkedHashMap<String, Object>() {

            @Override
            public Set<String> keySet() {
                // deliberately break the contract
                return null;
            }
        };
        // Populate with a dummy entry so the map is not empty (not required but clearer)
        badMap.put("dummy", new Object());
        Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        liveMapField.setAccessible(true);
        liveMapField.set(tracker, badMap);
        // when / then
        assertThrows(NullPointerException.class, () -> tracker.liveKeysAsOrderedList(), "If liveMap.keySet() returns null, constructing the ArrayList should throw NPE");
    }

    @Test
    void liveKeysAsOrderedList_propagatesConcurrentModificationException() throws Exception {
        // given – a map whose iterator throws CME during iteration
        Map<String, Object> cmeMap = new LinkedHashMap<String, Object>() {

            @Override
            public Set<String> keySet() {
                return new AbstractSet<String>() {

                    @Override
                    public Iterator<String> iterator() {
                        return new Iterator<String>() {

                            @Override
                            public boolean hasNext() {
                                throw new ConcurrentModificationException("simulated");
                            }

                            @Override
                            public String next() {
                                throw new ConcurrentModificationException("simulated");
                            }
                        };
                    }

                    @Override
                    public int size() {
                        return 1;
                    }
                };
            }
        };
        // Insert a dummy entry (the iterator will fail before it is used)
        cmeMap.put("any", new Object());
        Field liveMapField = AbstractComponentTracker.class.getDeclaredField("liveMap");
        liveMapField.setAccessible(true);
        liveMapField.set(tracker, cmeMap);
        // when / then
        assertThrows(ConcurrentModificationException.class, () -> tracker.liveKeysAsOrderedList(), "ConcurrentModificationException should propagate from the underlying map");
    }
}