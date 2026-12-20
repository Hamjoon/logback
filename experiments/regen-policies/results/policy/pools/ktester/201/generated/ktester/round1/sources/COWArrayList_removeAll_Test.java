package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;

@ExtendWith(MockitoExtension.class)
class COWArrayList_removeAll_Test {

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

        @Override
        public Iterator<E> iterator() {
            return Collections.emptyIterator();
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
     * Collection whose {@code contains} throws {@link ClassCastException}
     * when the element type does not match.
     */
    private static class ClassCastThrowingCollection implements Collection<String> {

        @Override
        public boolean contains(Object o) {
            // Simulate a bad cast inside the collection implementation
            if (!(o instanceof String)) {
                throw new ClassCastException("expected String");
            }
            return false;
        }

        // The rest of the methods are irrelevant for the test and are stubbed.
        @Override
        public int size() {
            return 0;
        }

        @Override
        public boolean isEmpty() {
            return false;
        }

        @Override
        public Iterator<String> iterator() {
            return Collections.emptyIterator();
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

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a new list before each test to guarantee isolation.
        cowaList = new COWArrayList<>(EMPTY_MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        cowaList = null;
    }

    /**
     * Forces the internal {@code fresh} flag to {@code true} so that we can
     * assert it becomes {@code false} (stale) after invoking {@code removeAll}.
     */
    private void setFreshTrue() throws Exception {
        Field freshField = COWArrayList.class.getDeclaredField("fresh");
        freshField.setAccessible(true);
        AtomicBoolean fresh = (AtomicBoolean) freshField.get(cowaList);
        fresh.set(true);
    }

    /**
     * Returns the current value of the internal {@code fresh} flag.
     */
    private boolean isFresh() throws Exception {
        Field freshField = COWArrayList.class.getDeclaredField("fresh");
        freshField.setAccessible(true);
        AtomicBoolean fresh = (AtomicBoolean) freshField.get(cowaList);
        return fresh.get();
    }

    @Test
    void removeAllShouldDeleteMatchingElementsAndReturnTrue() {
        // given – populate the list with a few elements
        cowaList.add(1);
        cowaList.add(2);
        cowaList.add(3);
        cowaList.add(4);
        // when – remove a subset of the elements
        Collection<Integer> toRemove = Arrays.asList(2, 4);
        boolean result = cowaList.removeAll(toRemove);
        // then – the method reports a change and the list contains only the remaining items
        assertTrue(result, "removeAll should return true when the list is modified");
        assertEquals(2, cowaList.size(), "List size should reflect the removed elements");
        assertTrue(cowaList.contains(1));
        assertTrue(cowaList.contains(3));
        assertFalse(cowaList.contains(2));
        assertFalse(cowaList.contains(4));
    }

    @Test
    void removeAllShouldReturnFalseWhenNoElementMatches() {
        // given – a list with distinct elements
        cowaList.add(10);
        cowaList.add(20);
        cowaList.add(30);
        // when – attempt to remove a collection that does not intersect the list
        Collection<Integer> toRemove = Arrays.asList(1, 2, 3);
        boolean result = cowaList.removeAll(toRemove);
        // then – no modification occurs and false is returned
        assertFalse(result, "removeAll should return false when nothing is removed");
        assertEquals(3, cowaList.size(), "List size must stay unchanged");
        assertTrue(cowaList.containsAll(Arrays.asList(10, 20, 30)));
    }

    @Test
    void removeAllWithEmptyCollectionShouldLeaveListUnchangedAndReturnFalse() {
        // given – a non‑empty list
        cowaList.add(5);
        cowaList.add(6);
        // when – an empty collection is supplied
        Collection<Integer> empty = Collections.emptyList();
        boolean result = cowaList.removeAll(empty);
        // then – list is unchanged and false is returned
        assertFalse(result, "removeAll should return false when the supplied collection is empty");
        assertEquals(2, cowaList.size(), "List size must remain the same");
        assertTrue(cowaList.containsAll(Arrays.asList(5, 6)));
    }

    @Test
    void removeAllShouldHandleNullElementsIfPresent() {
        // given – list containing a null element
        cowaList.add(null);
        cowaList.add(42);
        // when – we ask to remove null
        Collection<Object> toRemove = Collections.singletonList(null);
        boolean result = cowaList.removeAll(toRemove);
        // then – null is removed, method reports change, other elements stay intact
        assertTrue(result, "removeAll should return true when null is removed");
        assertEquals(1, cowaList.size());
        assertFalse(cowaList.contains(null));
        assertTrue(cowaList.contains(42));
    }

    @Test
    void removeAllShouldRemoveSingleMatchingElementAndMarkStale() throws Exception {
        // List starts with [1,2,3]
        cowaList.addAll(Arrays.asList(1, 2, 3));
        // make sure we can detect the stale transition
        setFreshTrue();
        // Remove collection [2,4] – only 2 is present
        Collection<Integer> toRemove = Arrays.asList(2, 4);
        boolean result = cowaList.removeAll(toRemove);
        assertTrue(result, "Expected true because an element was removed");
        assertEquals(Arrays.asList(1, 3), cowaList);
        assertFalse(isFresh(), "List should be marked as stale (fresh == false)");
    }

    @Test
    void removeAllWhenNoElementsMatchLeavesListUnchangedAndMarksStale() throws Exception {
        // List starts with [1,2]
        cowaList.addAll(Arrays.asList(1, 2));
        setFreshTrue();
        Collection<Integer> toRemove = Collections.singletonList(3);
        boolean result = cowaList.removeAll(toRemove);
        assertFalse(result, "Expected false because nothing was removed");
        assertEquals(Arrays.asList(1, 2), cowaList);
        assertFalse(isFresh(), "List should be marked as stale even when nothing is removed");
    }

    @Test
    void removeAllWithEmptyCollectionMarksStale() throws Exception {
        cowaList.addAll(Arrays.asList(7, 8));
        setFreshTrue();
        boolean result = cowaList.removeAll(Collections.emptyList());
        assertFalse(result);
        assertEquals(Arrays.asList(7, 8), cowaList);
        assertFalse(isFresh(), "fresh flag must be cleared even for empty collection");
    }

    @Test
    void removeAllWithNullCollectionThrowsNPE() {
        cowaList.addAll(Arrays.asList(1, 2));
        assertThrows(NullPointerException.class, () -> cowaList.removeAll(null), "Passing null should propagate NullPointerException from the underlying list");
    }

    @Test
    void removeAllOnEmptyListReturnsFalseWhenCollectionNonEmpty() throws Exception {
        // underlying list is empty
        setFreshTrue();
        Collection<Integer> toRemove = Arrays.asList(1, 2);
        boolean result = cowaList.removeAll(toRemove);
        assertFalse(result, "Removing from an empty list should return false");
        assertTrue(cowaList.isEmpty());
        assertFalse(isFresh(), "fresh flag must be cleared");
    }

    @Test
    void removeAllWithFullMatchClearsListAndMarksStale() throws Exception {
        cowaList.addAll(Arrays.asList(1, 2, 3));
        setFreshTrue();
        boolean result = cowaList.removeAll(Arrays.asList(1, 2, 3));
        assertTrue(result);
        assertTrue(cowaList.isEmpty(), "All elements should be removed");
        assertFalse(isFresh());
    }

    @Test
    void removeAllShouldRemoveNullWhenPresent() throws Exception {
        COWArrayList<Object> list = new COWArrayList<>(new Object[0]);
        list.add(null);
        list.add("a");
        list.add("b");
        // make list stale after operation
        Field freshField = COWArrayList.class.getDeclaredField("fresh");
        freshField.setAccessible(true);
        ((AtomicBoolean) freshField.get(list)).set(true);
        boolean result = list.removeAll(Collections.singletonList(null));
        assertTrue(result);
        assertEquals(Arrays.asList("a", "b"), list);
        assertFalse(((AtomicBoolean) freshField.get(list)).get());
    }

    @Test
    void removeAllShouldReturnFalseWhenNullNotPresent() throws Exception {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.addAll(Arrays.asList("x", "y"));
        setFreshTrue();
        boolean result = list.removeAll(Collections.singletonList(null));
        assertFalse(result);
        assertEquals(Arrays.asList("x", "y"), list);
        assertFalse(isFresh());
    }

    @Test
    void removeAllWithDuplicateEntriesInCollectionRemovesAllMatches() throws Exception {
        cowaList.addAll(Arrays.asList(1, 1, 2, 3));
        setFreshTrue();
        boolean result = cowaList.removeAll(Arrays.asList(1, 1, 2));
        assertTrue(result);
        assertEquals(Collections.singletonList(3), cowaList);
        assertFalse(isFresh());
    }

    @Test
    void removeAllAcceptsSetAsArgument() throws Exception {
        cowaList.addAll(Arrays.asList(1, 2, 3, 4));
        setFreshTrue();
        Set<Integer> toRemove = new HashSet<>(Arrays.asList(2, 4));
        boolean result = cowaList.removeAll(toRemove);
        assertTrue(result);
        assertEquals(Arrays.asList(1, 3), cowaList);
        assertFalse(isFresh());
    }

    @Test
    void removeAllSelfReferenceClearsList() throws Exception {
        cowaList.addAll(Arrays.asList(5, 6, 7));
        setFreshTrue();
        boolean result = cowaList.removeAll(cowaList);
        assertTrue(result);
        assertTrue(cowaList.isEmpty(), "Calling removeAll with itself should empty the list");
        assertFalse(isFresh());
    }

    @Test
    void removeAllWithMixedNullAndNonNullElements() throws Exception {
        COWArrayList<Object> list = new COWArrayList<>(new Object[0]);
        list.addAll(Arrays.asList("a", null, "b"));
        setFreshTrue();
        Collection<Object> toRemove = Arrays.asList("a", null);
        boolean result = list.removeAll(toRemove);
        assertTrue(result);
        assertEquals(Collections.singletonList("b"), list);
        assertFalse(isFresh());
    }

    @Test
    void removeAllWhenOnlyNonExistingElementProvidedReturnsFalse() throws Exception {
        COWArrayList<Object> list = new COWArrayList<>(new Object[0]);
        list.addAll(Arrays.asList(null, "a"));
        setFreshTrue();
        boolean result = list.removeAll(Collections.singletonList("c"));
        assertFalse(result);
        assertEquals(Arrays.asList(null, "a"), list);
        assertFalse(isFresh());
    }

    @Test
    void removeAllLargeExactMatchClearsList() throws Exception {
        List<Integer> numbers = new ArrayList<>();
        for (int i = 1; i <= 10; i++) numbers.add(i);
        cowaList.addAll(numbers);
        setFreshTrue();
        boolean result = cowaList.removeAll(numbers);
        assertTrue(result);
        assertTrue(cowaList.isEmpty());
        assertFalse(isFresh());
    }

    @Test
    void removeAllPropagatesIllegalStateExceptionFromCollection() {
        cowaList.addAll(Arrays.asList(1, 2));
        Collection<Integer> bad = new ThrowingCollection<>();
        assertThrows(IllegalStateException.class, () -> cowaList.removeAll(bad), "removeAll should propagate IllegalStateException thrown by the collection");
    }

    @Test
    void removeAllPropagatesClassCastExceptionFromCollection() {
        COWArrayList<Object> list = new COWArrayList<>(new Object[0]);
        list.addAll(Arrays.asList(1, "two"));
        Collection<String> bad = new ClassCastThrowingCollection();
        assertThrows(ClassCastException.class, () -> list.removeAll(bad), "removeAll should propagate ClassCastException thrown by the collection");
    }
}
