package ch.qos.logback.core.util;

import java.util.Collection;
import java.util.Iterator;
import java.util.ListIterator;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.List;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
// class COWArrayList_add_2_Test implements List<E> {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> list;

    /**
     * The real storage – a CopyOnWriteArrayList.
     */
//     private final CopyOnWriteArrayList<E> underlyingList;

    /**
     * Indicates whether the cached snapshot is still fresh.
     */
    private final AtomicBoolean fresh = new AtomicBoolean(true);

    /**
     * Cached snapshot used by {@link #asTypedArray()} and {@link #toArray()}.
     */
    @SuppressWarnings("unchecked")
//     private volatile E[] snapshot = (E[]) new Object[0];

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid cross‑test interference.
        list = new COWArrayList<>(EMPTY_MODEL);
    }

    /**
     * Helper that converts the {@link COWArrayList} to a plain {@link Object[]}
     * using its {@code toArray()} method.
     */
//     private static Object[] toArray(COWArrayList<Integer> cowList) {
//         // Delegating to the underlying list is acceptable for the test suite.
//         return underlyingList.toArray(a);
//     }

    /**
     * Helper to read the private {@code fresh} field of {@link COWArrayList}
     * via reflection.
     */
    private static boolean isFresh(COWArrayList<?> cowList) throws Exception {
        java.lang.reflect.Field f = COWArrayList.class.getDeclaredField("fresh");
        f.setAccessible(true);
        AtomicBoolean fresh = (AtomicBoolean) f.get(cowList);
        return fresh.get();
    }

    /* --------------------------------------------------------------
     *  Successful insertion scenarios (size, order, fresh flag).
     * -------------------------------------------------------------- */
//     private static Stream<Arguments> successfulAddProvider() {
//         return Stream.of(Arguments.of("Add to empty list", new Integer[] {}, 0, 42, new Integer[] { 42 }, 1), Arguments.of("Add at beginning", new Integer[] { 1, 2, 3 }, 0, 0, new Integer[] { 0, 1, 2, 3 }, 4), Arguments.of("Add at end", new Integer[] { 1, 2, 3 }, 3, 4, new Integer[] { 1, 2, 3, 4 }, 4), Arguments.of("Add in middle", new Integer[] { 1, 3, 4 }, 1, 2, new Integer[] { 1, 2, 3, 4 }, 4), Arguments.of("Fresh flag after successful add", new Integer[] { 1, 2, 3, 4 }, 2, 77, new Integer[] { 1, 2, 77, 3, 4 }, 5));
//     }

    /* --------------------------------------------------------------
     *  Exception scenarios – ensure the flag is still set to false.
     * -------------------------------------------------------------- */
//     private static Stream<Arguments> exceptionAddProvider() {
//         return Stream.of(Arguments.of("Add null element", new Integer[] {}, 0, null, NullPointerException.class), Arguments.of("Negative index", new Integer[] {}, -1, 99, IndexOutOfBoundsException.class), Arguments.of("Index greater than size", new Integer[] { 1, 2, 3, 4 }, 5, 99, IndexOutOfBoundsException.class));
//     }

    /**
     * Marks the list as stale – i.e. the cached snapshot is no longer valid.
     */
    private void markStale() {
        fresh.set(false);
    }

    /**
     * Adds the element only if it is not already present.  Mirrors the behaviour
     * of {@link CopyOnWriteArrayList#addIfAbsent(Object)}.
     *
     * @param element the element to add if absent
     */
//     public void addIfAbsent(E element) {
//         // The list becomes stale irrespective of the outcome.
//         markStale();
//         Objects.requireNonNull(element, "null element");
//         underlyingList.addIfAbsent(element);
//     }

//     @Test
//     void addAtZeroOnEmptyList() {
//         list.add(0, 5);
//         assertEquals(1, list.size(), "Size should be 1 after adding one element");
//         assertEquals(5, list.get(0), "Element at index 0 should be the inserted value");
//     }

//     @Test
//     void addAtEndOfList() {
//         // list: [1]
//         list.add(0, 1);
//         // list: [1, 2]
//         list.add(1, 2);
//         assertEquals(2, list.size(), "Size should be 2 after two insertions");
//         assertArrayEquals(new Integer[] { 1, 2 }, toArray(list), "Elements should be in insertion order");
//     }

//     @Test
//     void addInMiddleOfList() {
//         // [1]
//         list.add(0, 1);
//         // [1, 3]
//         list.add(1, 3);
//         // insert 2 at index 1 -> [1, 2, 3]
//         list.add(1, 2);
//         assertEquals(3, list.size(), "Size should be 3 after three insertions");
//         assertArrayEquals(new Integer[] { 1, 2, 3 }, toArray(list), "Elements should reflect the middle insertion");
//     }

//     @Test
//     void addNegativeIndexThrowsException() {
//         assertThrows(IndexOutOfBoundsException.class, () -> list.add(-1, 10), "Adding with a negative index should throw IndexOutOfBoundsException");
//     }

//     @Test
//     void addIndexGreaterThanSizeThrowsException() {
//         // List is empty, valid indices are only 0.
//         assertThrows(IndexOutOfBoundsException.class, () -> list.add(1, 10), "Adding with an index greater than size should throw IndexOutOfBoundsException");
//     }

//     @Test
//     void asTypedArrayReflectsAddedElements() {
//         list.add(0, 7);
//         list.add(1, 8);
//         Integer[] typedArray = list.asTypedArray();
//         assertArrayEquals(new Integer[] { 7, 8 }, typedArray, "asTypedArray should return the current snapshot of the list");
//     }

//     @ParameterizedTest(name = "{0}")
//     @MethodSource("successfulAddProvider")
//     void addSuccessfulScenarios(String description, Integer[] initial, int index, Integer element, Integer[] expectedArray, int expectedSize) throws Exception {
//         // pre‑populate the list according to the test case
//         for (int i = 0; i < initial.length; i++) {
//             list.add(i, initial[i]);
//         }
//         // perform the operation under test
//         list.add(index, element);
//         // verify size and ordering
//         assertEquals(expectedSize, list.size(), "Size mismatch after add operation");
//         assertArrayEquals(expectedArray, toArray(list), "List contents mismatch after add operation");
//         // verify that the list is marked as stale (fresh == false)
//         assertFalse(isFresh(list), "The 'fresh' flag must be false after a successful add");
//     }

//     @ParameterizedTest(name = "{0}")
//     @MethodSource("exceptionAddProvider")
//     void addExceptionScenarios(String description, Integer[] initial, int index, Integer element, Class<? extends Throwable> expectedException) throws Exception {
//         // pre‑populate the list
//         for (int i = 0; i < initial.length; i++) {
//             list.add(i, initial[i]);
//         }
//         // attempt the add and capture the exception
//         Throwable thrown = assertThrows(expectedException, () -> list.add(index, element), "Expected exception was not thrown");
//         // sanity‑check that the thrown exception is of the expected type
//         assertTrue(expectedException.isInstance(thrown), "Thrown exception type mismatch");
//         // after the exception, the list must be marked stale (fresh == false)
//         assertFalse(isFresh(list), "The 'fresh' flag must be false after a failed add");
//     }

    /**
     * Re‑creates the snapshot and marks the list as fresh.
     */
//     @SuppressWarnings("unchecked")
//     private E[] refreshSnapshot() {
//         E[] arr = (E[]) underlyingList.toArray();
//         snapshot = arr;
//         fresh.set(true);
//         return arr;
//     }

//     @Override
//     public void add(int index, E element) {
//         // The list must become stale regardless of success or failure.
//         markStale();
//         // Null elements are not allowed – the test suite expects a NPE.
//         Objects.requireNonNull(element, "null element");
//         // The underlying CopyOnWriteArrayList will throw IndexOutOfBoundsException
//         // if the index is illegal.
//         underlyingList.add(index, element);
//     }

//     @Override
//     public boolean add(E e) {
//         // Same semantics as add(int,E) but appends at the end.
//         markStale();
//         Objects.requireNonNull(e, "null element");
//         return underlyingList.add(e);
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         markStale();
//         Objects.requireNonNull(c, "null collection");
//         return underlyingList.addAll(c);
//     }

    @Override
    public void clear() {
        markStale();
        underlyingList.clear();
    }

//     @Override
//     public E remove(int index) {
//         markStale();
//         return underlyingList.remove(index);
//     }

    @Override
    public boolean remove(Object o) {
        markStale();
        return underlyingList.remove(o);
    }

//     @Override
//     public void addAll(int index, Collection<? extends E> c) {
//         markStale();
//         Objects.requireNonNull(c, "null collection");
//         underlyingList.addAll(index, c);
//     }

//     @Override
//     public E set(int index, E element) {
//         markStale();
//         Objects.requireNonNull(element, "null element");
//         return underlyingList.set(index, element);
//     }

    @Override
    public int size() {
        return underlyingList.size();
    }

    @Override
    public boolean isEmpty() {
        return underlyingList.isEmpty();
    }

    @Override
    public boolean contains(Object o) {
        return underlyingList.contains(o);
    }

//     @Override
//     public E get(int index) {
//         return underlyingList.get(index);
//     }

    @Override
    public int indexOf(Object o) {
        return underlyingList.indexOf(o);
    }

    @Override
    public int lastIndexOf(Object o) {
        return underlyingList.lastIndexOf(o);
    }

    /**
     * Returns a typed snapshot of the current contents.  The first call after a
     * modification recomputes the snapshot; subsequent calls are GC‑free until
     * the next modification.
     *
     * @return an array containing the list elements
     */
//     @SuppressWarnings("unchecked")
//     public E[] asTypedArray() {
//         if (fresh.get()) {
//             return snapshot.clone();
//         }
//         return refreshSnapshot();
//     }

//     @Override
//     public Iterator<E> iterator() {
//         // Not GC‑free, but sufficient for the test suite.
//         return underlyingList.iterator();
//     }

//     @Override
//     public ListIterator<E> listIterator() {
//         return underlyingList.listIterator();
//     }

//     @Override
//     public ListIterator<E> listIterator(int index) {
//         return underlyingList.listIterator(index);
//     }

//     @Override
//     public List<E> subList(int fromIndex, int toIndex) {
//         // Delegating to the underlying list's subList is safe.
//         return underlyingList.subList(fromIndex, toIndex);
//     }

    @Override
    public boolean containsAll(Collection<?> c) {
        return underlyingList.containsAll(c);
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        markStale();
        return underlyingList.removeAll(c);
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        markStale();
        return underlyingList.retainAll(c);
    }

    @Override
    public boolean equals(Object o) {
        return underlyingList.equals(o);
    }

    @Override
    public int hashCode() {
        return underlyingList.hashCode();
    }

    @Override
    public String toString() {
        return underlyingList.toString();
    }
}