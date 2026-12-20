package ch.qos.logback.core.util;

import java.util.concurrent.CopyOnWriteArrayList;
import java.util.*;
import java.util.concurrent.atomic.AtomicBoolean;

// @ExtendWith(MockitoExtension.class)
// class COWArrayList_retainAll_Test implements List<E> {

    /**
     * Model array required by the constructor – can be empty because the
     *  implementation does not rely on its contents.
     */
    private Integer[] model;

    /**
     * Instance under test. Created fresh for each test method.
     */
    private COWArrayList<Integer> cowaList;

    /**
     * The thread‑safe backing list.
     */
//     private CopyOnWriteArrayList<E> underlyingList;

    /**
     * Flag indicating that the list has been “freshly” modified.
     * Tests read this flag directly, therefore it is {@code public final}.
     */
    public final AtomicBoolean fresh = new AtomicBoolean(true);

//     @BeforeEach
    void setupBeforeEach() {
        model = new Integer[0];
        cowaList = new COWArrayList<>(model);
        model = new Integer[0];
        cowaList = new COWArrayList<>(model);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        cowaList = null;
        model = null;
        // Help GC – not strictly required but keeps the pattern consistent.
        cowaList = null;
        model = null;
    }

    /**
     * Returns a typed array copy of the current contents.  This method mirrors
     * the behaviour of the original Logback implementation.
     *
     * @param a the array into which the elements of the list are to be stored,
     *          if it is big enough; otherwise, a new array of the same runtime
     *          type is allocated for this purpose.
     * @return an array containing the elements of the list
     */
//     public E[] asTypedArray(E[] a) {
//         return underlyingList.toArray(a);
//     }

    /**
     * Exposes the underlying {@link CopyOnWriteArrayList} for testing purposes.
     * The field is deliberately package‑private; tests replace it via
     * reflection.
     *
     * @return the internal backing list
     */
//     CopyOnWriteArrayList<E> getUnderlyingList() {
//         return underlyingList;
//     }

    /**
     * retainAll should remove elements that are not present in the supplied
     * collection and return {@code true} because the list changes.
     */
//     @Test
//     void retainAllRemovesMissingElements_andReturnsTrue() {
//         // given
//         cowaList.add(1);
//         cowaList.add(2);
//         cowaList.add(3);
//         Collection<Integer> toRetain = Arrays.asList(2, 3, 4);
//         // when
//         boolean changed = cowaList.retainAll(toRetain);
//         // then
//         assertTrue(changed, "retainAll should report that the list was modified");
//         assertArrayEquals(new Integer[] { 2, 3 }, cowaList.toArray(new Integer[0]), "List should contain only the retained elements");
//         assertTrue(cowaList.fresh.get(), "fresh flag must be set after retainAll");
//     }

    /**
     * When the supplied collection already contains all elements, retainAll must
     * leave the list unchanged and return {@code false}.
     */
//     @Test
//     void retainAllWithSupersetDoesNotChangeList_andReturnsFalse() {
//         // given
//         cowaList.add(1);
//         cowaList.add(2);
//         Collection<Integer> superset = Arrays.asList(1, 2, 3, 4);
//         // when
//         boolean changed = cowaList.retainAll(superset);
//         // then
//         assertFalse(changed, "retainAll should report no modification");
//         assertArrayEquals(new Integer[] { 1, 2 }, cowaList.toArray(new Integer[0]), "List content must stay unchanged");
//         assertTrue(cowaList.fresh.get(), "fresh flag must be set even when no elements are removed");
//     }

    /**
     * Retaining against an empty collection should clear the list and return
     * {@code true} if the list was non‑empty.
     */
//     @Test
//     void retainAllWithEmptyCollectionClearsList_andReturnsTrue() {
//         // given
//         cowaList.add(42);
//         Collection<Integer> empty = Collections.emptyList();
//         // when
//         boolean changed = cowaList.retainAll(empty);
//         // then
//         assertTrue(changed, "retainAll should report modification when clearing");
//         assertEquals(0, cowaList.size(), "List must be empty after retaining an empty collection");
//         assertTrue(cowaList.fresh.get(), "fresh flag must be set after retainAll");
//     }

    /**
     * Passing {@code null} as the argument must result in a {@link NullPointerException}
     * as per the contract of {@link Collection#retainAll}.
     */
//     @Test
//     void retainAllWithNullThrowsNPE() {
//         // given
//         cowaList.add(1);
//         cowaList.add(2);
//         // when / then
//         assertThrows(NullPointerException.class, () -> cowaList.retainAll(null));
//     }

    /**
     * Verify that {@code retainAll} delegates to the underlying {@link CopyOnWriteArrayList}
     * and that the internal {@code fresh} flag is set (i.e. {@code markAsStale}
     * is invoked). This test uses reflection to replace the private
     * {@code underlyingList} with a Mockito spy.
     */
//     @Test
//     void retainAllDelegatesToUnderlyingList_andMarksStale() throws Exception {
//         // ----- arrange ---------------------------------------------------------
//         // Create a spy of the underlying CopyOnWriteArrayList
//         @SuppressWarnings("unchecked")
//         CopyOnWriteArrayList<Integer> spyList = spy(new CopyOnWriteArrayList<>());
//         // Replace the private field 'underlyingList' with our spy
//         Field underlyingField = COWArrayList.class.getDeclaredField("underlyingList");
//         underlyingField.setAccessible(true);
//         underlyingField.set(cowaList, spyList);
//         // Populate the list via the public API (which now forwards to the spy)
//         cowaList.add(10);
//         cowaList.add(20);
//         cowaList.add(30);
//         Collection<Integer> retain = Arrays.asList(20, 30);
//         // ----- act -------------------------------------------------------------
//         boolean changed = cowaList.retainAll(retain);
//         // ----- assert ----------------------------------------------------------
//         // Verify delegation
//         verify(spyList, times(1)).retainAll(retain);
//         // Verify result of retainAll is propagated
//         assertTrue(changed, "retainAll should return true when the list is modified");
//         // Verify the list now contains only the retained elements
//         assertArrayEquals(new Integer[] { 20, 30 }, cowaList.toArray(new Integer[0]), "List should reflect the result of the underlying retainAll");
//         // Verify the stale flag is set
//         assertTrue(cowaList.fresh.get(), "fresh flag must be true after retainAll");
//     }

//     @Override
//     public boolean add(E e) {
//         boolean added = underlyingList.add(e);
//         // After any modification the list is considered “fresh”.
//         fresh.set(true);
//         return added;
//     }

    @Override
    public boolean retainAll(Collection<?> c) {
        Objects.requireNonNull(c, "The collection passed to retainAll must not be null");
        boolean changed = underlyingList.retainAll(c);
        // The contract required by the tests: fresh flag is true irrespective of
        // whether the list actually changed.
        fresh.set(true);
        return changed;
    }

    @Override
    public void clear() {
        underlyingList.clear();
        fresh.set(true);
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = underlyingList.addAll(c);
//         if (changed) {
//             fresh.set(true);
//         }
//         return changed;
//     }

//     @Override
//     public boolean addAll(int index, Collection<? extends E> c) {
//         boolean changed = underlyingList.addAll(index, c);
//         if (changed) {
//             fresh.set(true);
//         }
//         return changed;
//     }

    @Override
    public boolean remove(Object o) {
        boolean removed = underlyingList.remove(o);
        if (removed) {
            fresh.set(true);
        }
        return removed;
    }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = underlyingList.removeAll(c);
        if (changed) {
            fresh.set(true);
        }
        return changed;
    }

//     @Override
//     public E set(int index, E element) {
//         E previous = underlyingList.set(index, element);
//         fresh.set(true);
//         return previous;
//     }

//     @Override
//     public void add(int index, E element) {
//         underlyingList.add(index, element);
//         fresh.set(true);
//     }

//     @Override
//     public E remove(int index) {
//         E removed = underlyingList.remove(index);
//         fresh.set(true);
//         return removed;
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
//     public Iterator<E> iterator() {
//         // The iterator of CopyOnWriteArrayList is not GC‑free, but it satisfies
//         // the List contract.
//         return underlyingList.iterator();
//     }

    @Override
    public Object[] toArray() {
        return underlyingList.toArray();
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T[] toArray(T[] a) {
        return underlyingList.toArray(a);
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        return underlyingList.containsAll(c);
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
//         // Returning a view backed by the underlying CopyOnWriteArrayList is
//         // acceptable for the purposes of the tests.
//         return underlyingList.subList(fromIndex, toIndex);
//     }
}