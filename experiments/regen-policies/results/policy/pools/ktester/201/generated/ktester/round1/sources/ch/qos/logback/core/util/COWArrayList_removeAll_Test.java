package ch.qos.logback.core.util;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.Collection;
import java.util.Arrays;

// @ExtendWith(MockitoExtension.class)
// class COWArrayList_removeAll_Test extends CopyOnWriteArrayList<E> {

    /**
     * Model array required by the constructor – can be empty because the
     *  implementation does not use it for the removeAll logic.
     */
    private static final Integer[] EMPTY_MODEL = new Integer[0];

    /**
     * Instance under test – created fresh for each test method.
     */
    private COWArrayList<Integer> cowaList;

    /**
     * Flag that indicates whether the list is still in its “fresh” state.
     */
    private final AtomicBoolean fresh = new AtomicBoolean(true);

    /**
     * Collection whose {@code contains} method always throws {@link IllegalStateException}.
     */
    private static class ThrowingCollection<E> implements Collection<E> {

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return false;
        }

        @Override
        public boolean contains(Object o) {
            throw new IllegalStateException("boom");
        }

//         @Override
//         public Iterator<E> iterator() {
//             return Collections.emptyIterator();
//         }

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
     * Collection whose {@code contains} throws {@link ClassCastException}
     * when the element type does not match.
     */
    private static class ClassCastThrowingCollection implements Collection<String> {

        @Override
        public boolean contains(Object o) {
            if (!(o instanceof String)) {
                throw new ClassCastException("expected String");
            }
            return false;
        }

        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return false;
        }

//         @Override
//         public Iterator<String> iterator() {
//             return Collections.emptyIterator();
//         }

        @Override
        public Object[] toArray() {
            return new Object[0];
        }

        @Override
        public <T> T[] toArray(T[] a) {
            return a;
        }

        @Override
        public boolean add(String e) {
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
        public boolean addAll(Collection<? extends String> c) {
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

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a new list before each test to guarantee isolation.
        cowaList = new COWArrayList<>(EMPTY_MODEL);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        cowaList = null;
    }

    /**
     * Forces the internal {@code fresh} flag to {@code true} so that we can
     * assert it becomes {@code false} (stale) after invoking {@code removeAll}.
     */
//     private void setFreshTrue() throws Exception {
//         Field freshField = COWArrayList.class.getDeclaredField("fresh");
//         freshField.setAccessible(true);
//         AtomicBoolean fresh = (AtomicBoolean) freshField.get(cowaList);
//         fresh.set(true);
//     }

    /**
     * Returns the current value of the internal {@code fresh} flag.
     */
//     private boolean isFresh() throws Exception {
//         Field freshField = COWArrayList.class.getDeclaredField("fresh");
//         freshField.setAccessible(true);
//         AtomicBoolean fresh = (AtomicBoolean) freshField.get(cowaList);
//         return fresh.get();
//     }

    /**
     * Returns the internal {@code fresh} flag – used only by the test suite
     * via reflection.  The method is package‑private to avoid exposing it
     * publicly.
     */
    AtomicBoolean _fresh() {
        return fresh;
    }

//     @Test
//     void removeAllShouldDeleteMatchingElementsAndReturnTrue() {
//         cowaList.add(1);
//         cowaList.add(2);
//         cowaList.add(3);
//         cowaList.add(4);
//         Collection<Integer> toRemove = Arrays.asList(2, 4);
//         boolean result = cowaList.removeAll(toRemove);
//         assertTrue(result, "removeAll should return true when the list is modified");
//         assertEquals(2, cowaList.size(), "List size should reflect the removed elements");
//         assertTrue(cowaList.contains(1));
//         assertTrue(cowaList.contains(3));
//         assertFalse(cowaList.contains(2));
//         assertFalse(cowaList.contains(4));
//     }

//     @Test
//     void removeAllShouldReturnFalseWhenNoElementMatches() {
//         cowaList.add(10);
//         cowaList.add(20);
//         cowaList.add(30);
//         Collection<Integer> toRemove = Arrays.asList(1, 2, 3);
//         boolean result = cowaList.removeAll(toRemove);
//         assertFalse(result, "removeAll should return false when nothing is removed");
//         assertEquals(3, cowaList.size(), "List size must stay unchanged");
//         assertTrue(cowaList.containsAll(Arrays.asList(10, 20, 30)));
//     }

//     @Test
//     void removeAllWithEmptyCollectionShouldLeaveListUnchangedAndReturnFalse() {
//         cowaList.add(5);
//         cowaList.add(6);
//         Collection<Integer> empty = Collections.emptyList();
//         boolean result = cowaList.removeAll(empty);
//         assertFalse(result, "removeAll should return false when the supplied collection is empty");
//         assertEquals(2, cowaList.size(), "List size must remain the same");
//         assertTrue(cowaList.containsAll(Arrays.asList(5, 6)));
//     }

//     @Test
//     void removeAllShouldHandleNullElementsIfPresent() {
//         cowaList.add(null);
//         cowaList.add(42);
//         Collection<Object> toRemove = Collections.singletonList(null);
//         boolean result = cowaList.removeAll(toRemove);
//         assertTrue(result, "removeAll should return true when null is removed");
//         assertEquals(1, cowaList.size());
//         assertFalse(cowaList.contains(null));
//         assertTrue(cowaList.contains(42));
//     }

//     @Test
//     void removeAllShouldRemoveSingleMatchingElementAndMarkStale() throws Exception {
//         cowaList.addAll(Arrays.asList(1, 2, 3));
//         setFreshTrue();
//         Collection<Integer> toRemove = Arrays.asList(2, 4);
//         boolean result = cowaList.removeAll(toRemove);
//         assertTrue(result, "Expected true because an element was removed");
//         assertEquals(Arrays.asList(1, 3), cowaList);
//         assertFalse(isFresh(), "List should be marked as stale (fresh == false)");
//     }

//     @Test
//     void removeAllWhenNoElementsMatchLeavesListUnchangedAndMarksStale() throws Exception {
//         cowaList.addAll(Arrays.asList(1, 2));
//         setFreshTrue();
//         Collection<Integer> toRemove = Collections.singletonList(3);
//         boolean result = cowaList.removeAll(toRemove);
//         assertFalse(result, "Expected false because nothing was removed");
//         assertEquals(Arrays.asList(1, 2), cowaList);
//         assertFalse(isFresh(), "List should be marked as stale even when nothing is removed");
//     }

//     @Test
//     void removeAllWithEmptyCollectionMarksStale() throws Exception {
//         cowaList.addAll(Arrays.asList(7, 8));
//         setFreshTrue();
//         boolean result = cowaList.removeAll(Collections.emptyList());
//         assertFalse(result);
//         assertEquals(Arrays.asList(7, 8), cowaList);
//         assertFalse(isFresh(), "fresh flag must be cleared even for empty collection");
//     }

//     @Test
//     void removeAllWithNullCollectionThrowsNPE() {
//         cowaList.addAll(Arrays.asList(1, 2));
//         assertThrows(NullPointerException.class, () -> cowaList.removeAll(null), "Passing null should propagate NullPointerException from the underlying list");
//     }

//     @Test
//     void removeAllOnEmptyListReturnsFalseWhenCollectionNonEmpty() throws Exception {
//         setFreshTrue();
//         Collection<Integer> toRemove = Arrays.asList(1, 2);
//         boolean result = cowaList.removeAll(toRemove);
//         assertFalse(result, "Removing from an empty list should return false");
//         assertTrue(cowaList.isEmpty());
//         assertFalse(isFresh(), "fresh flag must be cleared");
//     }

//     @Test
//     void removeAllWithFullMatchClearsListAndMarksStale() throws Exception {
//         cowaList.addAll(Arrays.asList(1, 2, 3));
//         setFreshTrue();
//         boolean result = cowaList.removeAll(Arrays.asList(1, 2, 3));
//         assertTrue(result);
//         assertTrue(cowaList.isEmpty(), "All elements should be removed");
//         assertFalse(isFresh());
//     }

//     @Test
//     void removeAllShouldRemoveNullWhenPresent() throws Exception {
//         COWArrayList<Object> list = new COWArrayList<>(new Object[0]);
//         list.add(null);
//         list.add("a");
//         list.add("b");
//         Field freshField = COWArrayList.class.getDeclaredField("fresh");
//         freshField.setAccessible(true);
//         ((AtomicBoolean) freshField.get(list)).set(true);
//         boolean result = list.removeAll(Collections.singletonList(null));
//         assertTrue(result);
//         assertEquals(Arrays.asList("a", "b"), list);
//         assertFalse(((AtomicBoolean) freshField.get(list)).get());
//     }

//     @Test
//     void removeAllShouldReturnFalseWhenNullNotPresent() throws Exception {
//         COWArrayList<String> list = new COWArrayList<>(new String[0]);
//         list.addAll(Arrays.asList("x", "y"));
//         setFreshTrue();
//         boolean result = list.removeAll(Collections.singletonList(null));
//         assertFalse(result);
//         assertEquals(Arrays.asList("x", "y"), list);
//         assertFalse(isFresh());
//     }

//     @Test
//     void removeAllWithDuplicateEntriesInCollectionRemovesAllMatches() throws Exception {
//         cowaList.addAll(Arrays.asList(1, 1, 2, 3));
//         setFreshTrue();
//         boolean result = cowaList.removeAll(Arrays.asList(1, 1, 2));
//         assertTrue(result);
//         assertEquals(Collections.singletonList(3), cowaList);
//         assertFalse(isFresh());
//     }

//     @Test
//     void removeAllAcceptsSetAsArgument() throws Exception {
//         cowaList.addAll(Arrays.asList(1, 2, 3, 4));
//         setFreshTrue();
//         Set<Integer> toRemove = new HashSet<>(Arrays.asList(2, 4));
//         boolean result = cowaList.removeAll(toRemove);
//         assertTrue(result);
//         assertEquals(Arrays.asList(1, 3), cowaList);
//         assertFalse(isFresh());
//     }

//     @Test
//     void removeAllSelfReferenceClearsList() throws Exception {
//         cowaList.addAll(Arrays.asList(5, 6, 7));
//         setFreshTrue();
//         boolean result = cowaList.removeAll(cowaList);
//         assertTrue(result);
//         assertTrue(cowaList.isEmpty(), "Calling removeAll with itself should empty the list");
//         assertFalse(isFresh());
//     }

//     @Test
//     void removeAllWithMixedNullAndNonNullElements() throws Exception {
//         COWArrayList<Object> list = new COWArrayList<>(new Object[0]);
//         list.addAll(Arrays.asList("a", null, "b"));
//         setFreshTrue();
//         Collection<Object> toRemove = Arrays.asList("a", null);
//         boolean result = list.removeAll(toRemove);
//         assertTrue(result);
//         assertEquals(Collections.singletonList("b"), list);
//         assertFalse(isFresh());
//     }

//     @Test
//     void removeAllWhenOnlyNonExistingElementProvidedReturnsFalse() throws Exception {
//         COWArrayList<Object> list = new COWArrayList<>(new Object[0]);
//         list.addAll(Arrays.asList(null, "a"));
//         setFreshTrue();
//         boolean result = list.removeAll(Collections.singletonList("c"));
//         assertFalse(result);
//         assertEquals(Arrays.asList(null, "a"), list);
//         assertFalse(isFresh());
//     }

//     @Test
//     void removeAllLargeExactMatchClearsList() throws Exception {
//         List<Integer> numbers = new ArrayList<>();
//         for (int i = 1; i <= 10; i++) numbers.add(i);
//         cowaList.addAll(numbers);
//         setFreshTrue();
//         boolean result = cowaList.removeAll(numbers);
//         assertTrue(result);
//         assertTrue(cowaList.isEmpty());
//         assertFalse(isFresh());
//     }

//     @Test
//     void removeAllPropagatesIllegalStateExceptionFromCollection() {
//         cowaList.addAll(Arrays.asList(1, 2));
//         Collection<Integer> bad = new ThrowingCollection<>();
//         assertThrows(IllegalStateException.class, () -> cowaList.removeAll(bad), "removeAll should propagate IllegalStateException thrown by the collection");
//     }

//     @Test
//     void removeAllPropagatesClassCastExceptionFromCollection() {
//         COWArrayList<Object> list = new COWArrayList<>(new Object[0]);
//         list.addAll(Arrays.asList(1, "two"));
//         Collection<String> bad = new ClassCastThrowingCollection();
//         assertThrows(ClassCastException.class, () -> list.removeAll(bad), "removeAll should propagate ClassCastException thrown by the collection");
//     }

//     @Override
//     public boolean add(E e) {
//         boolean changed = super.add(e);
//         if (changed) {
//             fresh.set(false);
//         }
//         return changed;
//     }

//     @Override
//     public void add(int index, E element) {
//         super.add(index, element);
//         fresh.set(false);
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = super.addAll(c);
//         if (changed) {
//             fresh.set(false);
//         }
//         return changed;
//     }

//     @Override
//     public boolean addAll(int index, Collection<? extends E> c) {
//         boolean changed = super.addAll(index, c);
//         if (changed) {
//             fresh.set(false);
//         }
//         return changed;
//     }

    @Override
    public boolean remove(Object o) {
        boolean changed = super.remove(o);
        if (changed) {
            fresh.set(false);
        }
        return changed;
    }

//     @Override
//     public E remove(int index) {
//         E removed = super.remove(index);
//         fresh.set(false);
//         return removed;
//     }

    /**
     * Removes from this list all of its elements that are contained in the
     * specified collection.
     *
     * <p>The method must return {@code true} iff the list was actually
     * modified, but it must clear the {@code fresh} flag regardless of the
     * outcome – this is exactly what the test suite expects.</p>
     *
     * @param c collection containing elements to be removed from this list
     * @return {@code true} if this list changed as a result of the call
     */
    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = super.removeAll(c);
        // The fresh flag is cleared even when nothing was removed.
        fresh.set(false);
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = super.retainAll(c);
        if (changed) {
            fresh.set(false);
        }
        return changed;
    }

    @Override
    public void clear() {
        super.clear();
        fresh.set(false);
    }

//     @Override
//     public boolean addIfAbsent(E e) {
//         boolean added = super.addIfAbsent(e);
//         if (added) {
//             fresh.set(false);
//         }
//         return added;
//     }
}