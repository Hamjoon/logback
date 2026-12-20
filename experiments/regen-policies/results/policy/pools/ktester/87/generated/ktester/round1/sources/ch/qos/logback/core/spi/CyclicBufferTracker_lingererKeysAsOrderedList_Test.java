import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.AbstractSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
// import java.util.concurrent.ConcurrentModificationException;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.helpers.CyclicBuffer;

@ExtendWith(MockitoExtension.class)
class CyclicBufferTracker_lingererKeysAsOrderedList_Test {

//     private CyclicBufferTracker<Object> tracker;

    private static final String KEY = "testKey";

    class CmeMap extends LinkedHashMap<String, Object> {

//         @Override
//         public Set<String> keySet() {
//             return new AbstractSet<String>() {
// 
//                 @Override
//                 public Iterator<String> iterator() {
//                     return new Iterator<String>() {
// 
//                         @Override
//                         public boolean hasNext() {
//                             throw new ConcurrentModificationException();
//                         }
// 
//                         @Override
//                         public String next() {
//                             throw new ConcurrentModificationException();
//                         }
// 
//                         @Override
//                         public void remove() {
//                             throw new UnsupportedOperationException();
//                         }
//                     };
//                 }
// 
//                 @Override
//                 public int size() {
//                     return 0;
//                 }
//             };
//         }
    }

    /**
     * A map whose {@code keySet()} iterator always throws {@link ConcurrentModificationException}.
     * Used in the concurrent‑modification test.
     */
//     class CmeMap extends LinkedHashMap<String, Object> {

        @Override
        public Set<String> keySet() {
            return new AbstractSet<String>() {

                @Override
                public Iterator<String> iterator() {
                    return new Iterator<String>() {

                        @Override
                        public boolean hasNext() {
                            throw new ConcurrentModificationException();
                        }

                        @Override
                        public String next() {
                            throw new ConcurrentModificationException();
                        }

                        @Override
                        public void remove() {
                            throw new UnsupportedOperationException();
                        }
                    };
                }

                @Override
                public int size() {
                    return 0;
                }
            };
        }
    }

//     class CmeMap extends LinkedHashMap<String, Object> {

        @Override
        public Set<String> keySet() {
            return new AbstractSet<String>() {

                @Override
                public Iterator<String> iterator() {
                    return new Iterator<String>() {

                        @Override
                        public boolean hasNext() {
                            throw new ConcurrentModificationException();
                        }

                        @Override
                        public String next() {
                            throw new ConcurrentModificationException();
                        }

                        @Override
                        public void remove() {
                            throw new UnsupportedOperationException();
                        }
                    };
                }

                @Override
                public int size() {
                    return 0;
                }
            };
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh tracker for every test to avoid cross‑test contamination
//         tracker = new CyclicBufferTracker<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the tracker does not hold onto resources between tests
        tracker = null;
    }

    /**
     * Helper to replace the internal lingerersMap with a custom map.
     */
//     private void setLingerersMap(Map<String, ?> customMap) throws Exception {
//         Field f = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
//         f.setAccessible(true);
//         f.set(tracker, customMap);
//     }

    private static Stream<String> emptyMapProvider() {
        return Stream.of("When the internal lingerersMap is empty, the method should return an empty list.");
    }

    /**
     * When no component has been moved to the lingerer map the method should
     * return an empty list.
     */
    @Test
    void lingererKeysAsOrderedList_isEmptyWhenNoLingerers() {
        List<String> lingererKeys = tracker.lingererKeysAsOrderedList();
        assertNotNull(lingererKeys, "The returned list must never be null");
        assertTrue(lingererKeys.isEmpty(), "Expected no lingerer keys");
    }

    /**
     * After a component is ended its key should appear in the lingerer list.
     */
    @Test
    void lingererKeysAsOrderedList_containsKeyAfterEndOfLife() {
        long now = 1000L;
        // create a component for the given key
        CyclicBuffer<Object> buffer = tracker.getOrCreate(KEY, now);
        assertNotNull(buffer, "Component should be created");
        // move the component to the lingerer map
        tracker.endOfLife(KEY);
        // the key must now be present in the lingerer list
        List<String> lingererKeys = tracker.lingererKeysAsOrderedList();
        assertNotNull(lingererKeys);
        assertEquals(1, lingererKeys.size(), "Exactly one lingerer key expected");
        assertEquals(KEY, lingererKeys.get(0), "Lingerer key should match the ended component key");
    }

    /**
     * Verify that the list returned is a copy – mutating it does not affect the
     * internal state of the tracker.
     */
    @Test
    void lingererKeysAsOrderedList_returnsCopy() {
        long now = 2000L;
        tracker.getOrCreate(KEY, now);
        tracker.endOfLife(KEY);
        List<String> firstCopy = tracker.lingererKeysAsOrderedList();
        assertFalse(firstCopy.isEmpty());
        // modify the returned list
        firstCopy.clear();
        // a new call should still return the original key
        List<String> secondCopy = tracker.lingererKeysAsOrderedList();
        assertEquals(1, secondCopy.size(), "Internal state must remain unchanged after external list mutation");
        assertEquals(KEY, secondCopy.get(0));
    }

    /**
     * Helper to obtain the private/protected lingerersMap field from
     * AbstractComponentTracker via reflection.
     */
//     @SuppressWarnings("unchecked")
//     private Map<String, ?> getLingerersMap() throws Exception {
//         Field f = AbstractComponentTracker.class.getDeclaredField("lingerersMap");
//         f.setAccessible(true);
//         return ((Map<String, ?>) (f.get(tracker)));
//     }

    /* ---------- group: lingerersKeysAsOrderedList_multipleEntries ---------- */
    @Test
    void lingererKeysAsOrderedList_multipleEntries() throws Exception {
        // insert three distinct keys
        for (String k : List.of("alpha", "beta", "gamma")) {
            tracker.getOrCreate(k, System.currentTimeMillis());
            tracker.endOfLife(k);
        }
        List<String> result = tracker.lingererKeysAsOrderedList();
        assertEquals(List.of("alpha", "beta", "gamma"), result, "The list must contain exactly the inserted keys in insertion order");
    }

    /* ---------- group: lingerersKeysAsOrderedList_preservesInsertionOrder ---------- */
    @Test
    void lingererKeysAsOrderedList_preservesInsertionOrder() throws Exception {
        for (String k : List.of("first", "second", "third", "fourth")) {
            tracker.getOrCreate(k, System.currentTimeMillis());
            tracker.endOfLife(k);
        }
        List<String> result = tracker.lingererKeysAsOrderedList();
        assertEquals(List.of("first", "second", "third", "fourth"), result, "Returned list must reflect the insertion order of the keys");
    }

    /* ---------- group: lingerersKeysAsOrderedList_snapshotIndependence ---------- */
    @Test
    void lingererKeysAsOrderedList_snapshotIndependence() throws Exception {
        // initial keys
        for (String k : List.of("one", "two")) {
            tracker.getOrCreate(k, System.currentTimeMillis());
            tracker.endOfLife(k);
        }
        // capture first snapshot
        List<String> first = tracker.lingererKeysAsOrderedList();
        assertEquals(List.of("one", "two"), first);
        // modify internal map by adding a third key
        tracker.getOrCreate("three", System.currentTimeMillis());
        tracker.endOfLife("three");
        // first snapshot must stay unchanged
        assertEquals(List.of("one", "two"), first, "Previously captured list must remain unchanged after internal modification");
        // second call reflects the new state
        List<String> second = tracker.lingererKeysAsOrderedList();
        assertEquals(List.of("one", "two", "three"), second);
    }

    /* ---------- group: lingerersKeysAsOrderedList_returnListIsMutable ---------- */
    @Test
    void lingererKeysAsOrderedList_returnListIsMutable() throws Exception {
        for (String k : List.of("a", "b")) {
            tracker.getOrCreate(k, System.currentTimeMillis());
            tracker.endOfLife(k);
        }
        List<String> mutable = tracker.lingererKeysAsOrderedList();
        // the list should be mutable – add a new element
        mutable.add("c");
        assertTrue(mutable.contains("c"), "Returned list must allow mutation");
        // internal map must stay unchanged (still only two keys)
        List<String> after = tracker.lingererKeysAsOrderedList();
        assertEquals(2, after.size(), "Mutating the returned list must not affect the tracker's internal state");
    }

    /* ---------- group: lingerersKeysAsOrderedList_nullKeyHandling ---------- */
    @Test
    void lingererKeysAsOrderedList_nullKeyHandling() throws Exception {
        // Directly manipulate the map to insert a null key.
        @SuppressWarnings("unchecked")
        Map<String, Object> map = (Map<String, Object>) getLingerersMap();
        // null entry
        map.put(null, null);
        // a normal entry
        map.put("valid", null);
        List<String> result = tracker.lingererKeysAsOrderedList();
        assertEquals(2, result.size(), "Both null and valid keys must be present");
        assertNull(result.get(0), "Null key should be the first element (preserving insertion order)");
        assertEquals("valid", result.get(1), "Second element must be the non‑null key");
    }

    /* ---------- group: lingererKeysAsOrderedList_nullMap ---------- */
    @Test
    void lingererKeysAsOrderedList_nullMap() throws Exception {
        // Force the internal map to null
        setLingerersMap(null);
        assertThrows(NullPointerException.class, () -> tracker.lingererKeysAsOrderedList(), "Calling the method when lingerersMap is null must throw NPE");
    }

    /* ---------- group: lingererKeysAsOrderedList_concurrentModification ---------- */
//     @Test
//     void lingererKeysAsOrderedList_concurrentModification() throws Exception {
//         // Replace the map with a custom implementation that throws CME during iteration
//         class CmeMap extends LinkedHashMap<String, Object> {
// 
//             @Override
//             public Set<String> keySet() {
//                 return new AbstractSet<String>() {
// 
//                     @Override
//                     public Iterator<String> iterator() {
//                         return new Iterator<String>() {
// 
//                             @Override
//                             public boolean hasNext() {
//                                 throw new ConcurrentModificationException();
//                             }
// 
//                             @Override
//                             public String next() {
//                                 throw new ConcurrentModificationException();
//                             }
// 
//                             @Override
//                             public void remove() {
//                                 throw new UnsupportedOperationException();
//                             }
//                         };
//                     }
// 
//                     @Override
//                     public int size() {
//                         return 0;
//                     }
//                 };
//             }
//         }
//         setLingerersMap(new CmeMap());
//         assertThrows(ConcurrentModificationException.class, () -> tracker.lingererKeysAsOrderedList(), "A ConcurrentModificationException should be propagated if the map is modified during iteration");
//     }

    /* --------------------------------------------------------------
    Parameterized test for empty‑map scenario (mirrors JSON group)
    --------------------------------------------------------------
     */
    @ParameterizedTest(name = "{index} - {0}")
    @MethodSource("emptyMapProvider")
    void lingererKeysAsOrderedList_emptyMap(String description) {
        // No setup needed – tracker starts with an empty lingerersMap
        List<String> result = tracker.lingererKeysAsOrderedList();
        assertNotNull(result);
        assertTrue(result.isEmpty(), description);
    }
}