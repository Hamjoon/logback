package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class COWArrayList_addAll_2_Test {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> cowaList;

    /**
     * A collection whose {@code iterator()} throws a {@link RuntimeException}.
     */
    private static class RuntimeExceptionCollection<E> implements Collection<E> {

        @Override
        public int size() {
            return 1;
        }

        @Override
        public boolean isEmpty() {
            return false;
        }

        @Override
        public boolean contains(Object o) {
            return false;
        }

        @Override
        public Iterator<E> iterator() {
            throw new RuntimeException("boom");
        }

        @Override
        public Object[] toArray() {
            return new Object[0];
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return a;
        }

        @Override
        public boolean add(E e) {
            return false;
        }

        @Override
        public boolean remove(Object o) {
            return false;
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return false;
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return false;
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return false;
        }

        @Override
        public void clear() {
        }
    }

    /**
     * A collection that throws {@link ConcurrentModificationException}
     *        during iteration.
     */
    private static class ConcurrentModificationCollection<E> implements Collection<E> {

        private final List<E> backing = new ArrayList<>(Arrays.asList((E) "a", (E) "b"));

        @Override
        public int size() {
            return backing.size();
        }

        @Override
        public boolean isEmpty() {
            return backing.isEmpty();
        }

        @Override
        public boolean contains(Object o) {
            return backing.contains(o);
        }

        @Override
        public Iterator<E> iterator() {
            return new Iterator<E>() {

                private final Iterator<E> it = backing.iterator();

                private int count = 0;

                @Override
                public boolean hasNext() {
                    return it.hasNext();
                }

                @Override
                public E next() {
                    if (count == 0) {
                        // modify the collection during iteration to trigger CME
                        backing.add((E) "c");
                    }
                    count++;
                    return it.next();
                }
            };
        }

        @Override
        public Object[] toArray() {
            return backing.toArray();
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return backing.toArray(a);
        }

        @Override
        public boolean add(E e) {
            return backing.add(e);
        }

        @Override
        public boolean remove(Object o) {
            return backing.remove(o);
        }

        @Override
        public boolean containsAll(Collection<?> c) {
            return backing.containsAll(c);
        }

        @Override
        public boolean addAll(Collection<? extends E> c) {
            return backing.addAll(c);
        }

        @Override
        public boolean removeAll(Collection<?> c) {
            return backing.removeAll(c);
        }

        @Override
        public boolean retainAll(Collection<?> c) {
            return backing.retainAll(c);
        }

        @Override
        public void clear() {
            backing.clear();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Fresh instance for every test
        cowaList = new COWArrayList<>(EMPTY_MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        cowaList = null;
    }

    /**
     * Returns the current value of the private {@code fresh} flag.
     */
    private boolean isFresh(COWArrayList<?> list) throws Exception {
        Field f = COWArrayList.class.getDeclaredField("fresh");
        f.setAccessible(true);
        AtomicBoolean fresh = (AtomicBoolean) f.get(list);
        return fresh.get();
    }

    /**
     * Sets the private {@code fresh} flag to a desired value.
     */
    private void setFresh(COWArrayList<?> list, boolean value) throws Exception {
        Field f = COWArrayList.class.getDeclaredField("fresh");
        f.setAccessible(true);
        AtomicBoolean fresh = (AtomicBoolean) f.get(list);
        fresh.set(value);
    }

    private static Stream<Arguments> validAdditionsProvider() {
        return Stream.of(Arguments.of(0, Arrays.asList("a", "b", "c"), new String[] { "a", "b", "c" }), Arguments.of(2, Arrays.asList("x", "y"), new String[] { "a", "b", "x", "y", "c" }), Arguments.of(5, Collections.singletonList("z"), new String[] { "a", "b", "x", "y", "c", "z" }));
    }

    @Test
    void addAllAtEndAppendsElementsAndReturnsTrue() {
        cowaList.add(1);
        List<Integer> toAdd = Arrays.asList(2, 3);
        boolean result = cowaList.addAll(1, toAdd);
        assertTrue(result, "addAll should return true when the list is modified");
        assertArrayEquals(new Integer[] { 1, 2, 3 }, cowaList.toArray(), "Elements should be appended in the correct order");
    }

    @Test
    void addAllAtZeroInsertsElementsAtBeginning() {
        List<Integer> toAdd = Arrays.asList(5, 6);
        boolean result = cowaList.addAll(0, toAdd);
        assertTrue(result);
        assertArrayEquals(new Integer[] { 5, 6 }, cowaList.toArray(), "Elements should be inserted at the start of the list");
    }

    @Test
    void addAllWithEmptyCollectionDoesNotModifyListAndReturnsFalse() {
        cowaList.add(10);
        Collection<Integer> empty = Collections.emptyList();
        boolean result = cowaList.addAll(0, empty);
        assertFalse(result, "addAll should return false when the collection is empty");
        assertArrayEquals(new Integer[] { 10 }, cowaList.toArray(), "List content must remain unchanged");
    }

    @Test
    void addAllWithInvalidIndexThrowsIndexOutOfBoundsException() {
        cowaList.add(1);
        List<Integer> toAdd = Arrays.asList(2, 3);
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.addAll(5, toAdd), "Adding at an index greater than size should throw IndexOutOfBoundsException");
    }

//     @Test
//     void addAllAtBeginningOnEmptyList() {
//         List<String> toAdd = Arrays.asList("a", "b", "c");
//         boolean result = cowaList.addAll(0, toAdd);
//         assertTrue(result, "addAll should return true for a non‑empty collection");
//         assertArrayEquals(new String[] { "a", "b", "c" }, cowaList.toArray(), "Elements must appear in insertion order");
//         assertEquals(3, cowaList.size());
//         assertDoesNotThrow(() -> assertFalse(isFresh(cowaList)), "fresh flag must be false after modification");
//     }

//     @Test
//     void addAllInMiddleOfExistingList() {
//         cowaList.addAll(0, Arrays.asList("a", "b", "c"));
//         boolean result = cowaList.addAll(2, Arrays.asList("x", "y"));
//         assertTrue(result);
//         assertArrayEquals(new String[] { "a", "b", "x", "y", "c" }, cowaList.toArray());
//         assertEquals(5, cowaList.size());
//         assertFalse(isFresh(cowaList));
//     }

//     @Test
//     void addAllAtEndAppendsSingleElement() {
//         cowaList.addAll(0, Arrays.asList("a", "b", "x", "y", "c"));
//         boolean result = cowaList.addAll(5, Collections.singletonList("z"));
//         assertTrue(result);
//         assertArrayEquals(new String[] { "a", "b", "x", "y", "c", "z" }, cowaList.toArray());
//         assertEquals(6, cowaList.size());
//         assertFalse(isFresh(cowaList));
//     }

    @Test
    void addAllWithNullCollectionThrowsNPE() {
        assertThrows(NullPointerException.class, () -> cowaList.addAll(0, null), "Passing null collection must throw NullPointerException");
    }

    @Test
    void addAllWithNegativeIndexThrowsIOOBE() {
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.addAll(-1, Arrays.asList(1)), "Negative index must cause IndexOutOfBoundsException");
    }

    @Test
    void addAllWithIndexGreaterThanSizeThrowsIOOBE() {
        cowaList.addAll(0, Arrays.asList(1, 2));
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.addAll(10, Arrays.asList(3)), "Index greater than size must cause IndexOutOfBoundsException");
    }

    @Test
    void addAllWithNullElementsInCollection() {
        cowaList.addAll(0, Arrays.asList(1, 2, 3, 4));
        boolean result = cowaList.addAll(3, Arrays.asList(null, 5));
        assertTrue(result);
        assertArrayEquals(new Integer[] { 1, 2, 3, null, 5, 4 }, cowaList.toArray(), "Null element must be inserted at the requested position");
        assertEquals(6, cowaList.size());
        assertFalse(isFresh(cowaList));
    }

    @Test
    void freshFlagBecomesFalseAfterAddAll() throws Exception {
        setFresh(cowaList, true);
        assertTrue(isFresh(cowaList), "pre‑condition: fresh flag true");
        cowaList.addAll(0, Collections.singletonList(42));
        assertFalse(isFresh(cowaList), "fresh flag must be cleared after modification");
    }

//     @Test
//     void addAllAllowsDuplicateElements() {
//         cowaList.addAll(0, Arrays.asList("a", "b", "c"));
//         boolean result = cowaList.addAll(1, Arrays.asList("b", "c"));
//         assertTrue(result);
//         assertArrayEquals(new String[] { "a", "b", "b", "c", "c" }, cowaList.toArray(), "Duplicates must be inserted and list size grows");
//         assertEquals(5, cowaList.size());
//     }

    @Test
    void addAllWithSelfCollectionThrowsIllegalArgumentException() {
        cowaList.addAll(0, Arrays.asList(1, 2));
        assertThrows(IllegalArgumentException.class, () -> cowaList.addAll(0, cowaList), "Adding the list to itself must throw IllegalArgumentException");
    }

//     @Test
//     void iteratorDoesNotSeeElementsAddedAfterCreation() {
//         cowaList.addAll(0, Arrays.asList("a", "b", "c"));
//         // snapshot of ["a","b","c"]
//         Iterator<Object> it = cowaList.iterator();
//         // modify underlying list
//         cowaList.addAll(2, Arrays.asList("x", "y"));
//         List<Object> iterated = new ArrayList<>();
//         it.forEachRemaining(iterated::add);
//         assertEquals(Arrays.asList("a", "b", "c"), iterated, "Iterator must reflect snapshot taken before modification");
//         assertFalse(isFresh(cowaList), "fresh flag must be false after modification");
//     }

//     @Test
//     void addAllAcceptsUnmodifiableCollection() {
//         List<String> source = Collections.unmodifiableList(Arrays.asList("u1", "u2"));
//         boolean result = cowaList.addAll(0, source);
//         assertTrue(result);
//         assertArrayEquals(new String[] { "u1", "u2" }, cowaList.toArray());
//         assertEquals(2, cowaList.size());
//         assertFalse(isFresh(cowaList));
//     }

    @Test
    void addAllHandlesLargeCollectionEfficiently() {
        List<Integer> thousand = new ArrayList<>(1000);
        for (int i = 0; i < 1000; i++) {
            thousand.add(i);
        }
        boolean result = cowaList.addAll(0, thousand);
        assertTrue(result);
        assertEquals(1000, cowaList.size());
        assertEquals(Integer.valueOf(0), cowaList.get(0));
        assertEquals(Integer.valueOf(999), cowaList.get(999));
        assertFalse(isFresh(cowaList));
    }

    @Test
    void addAllWithOnlyNullElements() {
        boolean result = cowaList.addAll(0, Arrays.asList(null, null));
        assertTrue(result);
        assertArrayEquals(new Object[] { null, null }, cowaList.toArray(), "Both null elements must be present");
        assertEquals(2, cowaList.size());
        assertFalse(isFresh(cowaList));
    }

    @Test
    void addAllNullCollectionNegativeIndexThrowsIOOBEFirst() {
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.addAll(-1, null), "IndexOutOfBoundsException must be thrown before NullPointerException");
    }

    @Test
    void addAllNullCollectionIndexBeyondSizeThrowsIOOBEFirst() {
        assertThrows(IndexOutOfBoundsException.class, () -> cowaList.addAll(10, null), "IndexOutOfBoundsException must be thrown before NullPointerException");
    }

    @Test
    void addAllPropagatesRuntimeExceptionFromCollection() {
        Collection<Integer> bad = new RuntimeExceptionCollection<>();
        assertThrows(RuntimeException.class, () -> cowaList.addAll(0, bad), "RuntimeException from collection.iterator() must propagate");
    }

    @Test
    void addAllPropagatesConcurrentModificationExceptionFromCollection() {
        Collection<Integer> bad = new ConcurrentModificationCollection<>();
        assertThrows(ConcurrentModificationException.class, () -> cowaList.addAll(0, bad), "ConcurrentModificationException should bubble up");
    }

//     @ParameterizedTest(name = "addAll at index {0} with collection {1}")
//     @MethodSource("validAdditionsProvider")
//     void addAllParameterizedValid(int index, List<String> toAdd, String[] expected) {
//         if (cowaList.isEmpty()) {
//             cowaList.addAll(0, Arrays.asList("a", "b", "c"));
//         }
//         boolean result = cowaList.addAll(index, toAdd);
//         assertTrue(result);
//         assertArrayEquals(expected, cowaList.toArray(), "Resulting array must match expected ordering");
//         assertFalse(isFresh(cowaList));
//     }
}