package ch.qos.logback.core.util;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.CopyOnWriteArrayList;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.util.Collections;
import org.junit.jupiter.api.BeforeEach;
import java.util.List;
import org.junit.jupiter.api.Test;
import java.util.Collection;
import java.util.ArrayList;
import java.util.Arrays;
import java.lang.reflect.Field;
import org.junit.jupiter.api.AfterEach;
import static org.junit.jupiter.api.Assertions.*;

class COWArrayList_addAll_2_Test {

    private COWArrayList<Integer> cowaList;

    private Integer[] model = new Integer[0];

    /**
     * The real storage.
     */
//     final CopyOnWriteArrayList<E> underlyingList;

    /**
     * Flag that is {@code true} when the snapshot that a client may have
     * (via {@code toArray()} or {@code asTypedArray()}) reflects the
     * current state of the list.  Any mutating operation must set it to
     * {@code false}.
     */
    final AtomicBoolean fresh = new AtomicBoolean(true);

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh list for each test to avoid cross‑test interference
        cowaList = new COWArrayList<>(model);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure the reference is cleared between tests
        cowaList = null;
    }

    /* --------------------------------------------------------------------- */
    private static void assertFreshIsFalse(COWArrayList<?> list) throws Exception {
        Field freshField = COWArrayList.class.getDeclaredField("fresh");
        freshField.setAccessible(true);
        AtomicBoolean fresh = (AtomicBoolean) freshField.get(list);
        assertFalse(fresh.get(), "The internal 'fresh' flag must be false after addAll");
    }

    /**
     * Returns the underlying {@link CopyOnWriteArrayList}.  Package‑private
     *  for the test suite.
     */
//     CopyOnWriteArrayList<E> getUnderlyingList() {
//         try {
//             Field f = COWArrayList.class.getDeclaredField("underlyingList");
//             f.setAccessible(true);
//             return (CopyOnWriteArrayList<T>) f.get(list);
//         } catch (Exception e) {
//             throw new RuntimeException(e);
//         }
//     }

    // Additional convenience method used by the original code base.
//     public void addIfAbsent(E element) {
//         underlyingList.addIfAbsent(element);
//         fresh.set(false);
//     }

//     @Test
//     void addAllAtMiddleIndexReturnsTrueAndInsertsElements() {
//         // given
//         cowaList.add(1);
//         cowaList.add(3);
//         Collection<Integer> toAdd = Arrays.asList(2, 4);
//         // when
//         boolean result = cowaList.addAll(1, toAdd);
//         // then
//         assertTrue(result, "addAll should return true when collection is non‑empty");
//         assertEquals(4, cowaList.size());
//         assertArrayEquals(new Integer[] { 1, 2, 4, 3 }, cowaList.toArray(new Integer[0]));
//         CopyOnWriteArrayList<Integer> underlying = getUnderlyingList(cowaList);
//         assertEquals(4, underlying.size());
//         assertArrayEquals(new Integer[] { 1, 2, 4, 3 }, underlying.toArray(new Integer[0]));
//     }

//     @Test
//     void addAllWithEmptyCollectionReturnsFalseAndLeavesListUnchanged() {
//         cowaList.add(10);
//         cowaList.add(20);
//         Collection<Integer> empty = Collections.emptyList();
//         boolean result = cowaList.addAll(1, empty);
//         assertFalse(result, "addAll should return false when the collection is empty");
//         assertEquals(2, cowaList.size());
//         assertArrayEquals(new Integer[] { 10, 20 }, cowaList.toArray(new Integer[0]));
//         CopyOnWriteArrayList<Integer> underlying = getUnderlyingList(cowaList);
//         assertEquals(2, underlying.size());
//     }

    @Test
    void addAllWithNullCollectionThrowsNullPointerException() {
        cowaList.add(5);
        assertThrows(NullPointerException.class, () -> cowaList.addAll(0, null), "addAll should propagate NullPointerException when collection is null");
    }

    /**
     * Group: addAll with non‑empty collection at start of list
     */
    @Test
    void addAllAtStartWithNonEmptyCollection() throws Exception {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        Collection<String> col = Arrays.asList("alpha", "beta");
        boolean result = list.addAll(0, col);
        assertTrue(result);
        assertArrayEquals(new String[] { "alpha", "beta" }, list.toArray(new String[0]));
        assertFreshIsFalse(list);
    }

    /**
     * Group: addAll with non‑empty collection at end of list (append)
     */
    @Test
    void addAllAppendAtEnd() throws Exception {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("alpha");
        list.add("beta");
        Collection<String> col = Collections.singletonList("gamma");
        boolean result = list.addAll(2, col);
        assertTrue(result);
        assertArrayEquals(new String[] { "alpha", "beta", "gamma" }, list.toArray(new String[0]));
        assertFreshIsFalse(list);
    }

    /**
     * Group: addAll with empty collection (middle index)
     */
    @Test
    void addAllEmptyCollectionDoesNotModifyList() throws Exception {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("alpha");
        list.add("beta");
        list.add("gamma");
        Collection<String> empty = Collections.emptyList();
        boolean result = list.addAll(1, empty);
        assertFalse(result);
        assertArrayEquals(new String[] { "alpha", "beta", "gamma" }, list.toArray(new String[0]));
        assertFreshIsFalse(list);
    }

    /**
     * Group: addAll with negative index
     */
    @Test
    void addAllNegativeIndexThrows() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("delta");
        Collection<String> col = Collections.singletonList("epsilon");
        assertThrows(IndexOutOfBoundsException.class, () -> list.addAll(-1, col));
    }

    /**
     * Group: addAll with index greater than size
     */
    @Test
    void addAllIndexGreaterThanSizeThrows() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("a");
        list.add("b");
        Collection<String> col = Collections.singletonList("c");
        assertThrows(IndexOutOfBoundsException.class, () -> list.addAll(5, col));
    }

    /**
     * Group: addAll with null collection
     */
    @Test
    void addAllNullCollectionThrows() {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("x");
        assertThrows(NullPointerException.class, () -> list.addAll(0, null));
    }

    /**
     * Group: addAll marks list as stale (fresh flag)
     */
    @Test
    void addAllAlwaysMarksFreshFalse() throws Exception {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("first");
        Collection<String> col = Collections.singletonList("zeta");
        boolean result = list.addAll(1, col);
        assertTrue(result);
        assertFreshIsFalse(list);
    }

    /**
     * Group: addAll with non‑empty collection inserted in the middle of the list
     */
    @Test
    void addAllInsertInMiddle() throws Exception {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("alpha");
        list.add("beta");
        list.add("gamma");
        Collection<String> col = Arrays.asList("x", "y");
        boolean result = list.addAll(1, col);
        assertTrue(result);
        assertArrayEquals(new String[] { "alpha", "x", "y", "beta", "gamma" }, list.toArray(new String[0]));
        assertFreshIsFalse(list);
    }

    /**
     * Group: addAll with collection that contains a null element
     */
    @Test
    void addAllCollectionWithNullElementThrows() throws Exception {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        Collection<String> col = Arrays.asList("a", null);
        assertThrows(NullPointerException.class, () -> list.addAll(0, col));
        assertFreshIsFalse(list);
    }

    /**
     * Group: addAll with the same list as source (self‑addition)
     */
    @Test
    void addAllSelfAdditionDuplicatesSnapshot() throws Exception {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("a");
        list.add("b");
        boolean result = list.addAll(1, list);
        assertTrue(result);
        assertArrayEquals(new String[] { "a", "a", "b", "b" }, list.toArray(new String[0]));
        assertFreshIsFalse(list);
    }

    /**
     * Group: addAll with empty collection at the start of a non‑empty list
     */
    @Test
    void addAllEmptyAtStartDoesNotChangeList() throws Exception {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        list.add("alpha");
        list.add("beta");
        Collection<String> empty = Collections.emptyList();
        boolean result = list.addAll(0, empty);
        assertFalse(result);
        assertArrayEquals(new String[] { "alpha", "beta" }, list.toArray(new String[0]));
        assertFreshIsFalse(list);
    }

    /**
     * Group: addAll with an unmodifiable collection
     */
    @Test
    void addAllWithUnmodifiableCollectionSucceeds() throws Exception {
        COWArrayList<String> list = new COWArrayList<>(new String[0]);
        List<String> mutable = Arrays.asList("u1", "u2");
        Collection<String> unmodifiable = Collections.unmodifiableList(mutable);
        boolean result = list.addAll(0, unmodifiable);
        assertTrue(result);
        assertArrayEquals(new String[] { "u1", "u2" }, list.toArray(new String[0]));
        assertFreshIsFalse(list);
    }

    /* --------------------------------------------------------------------- */
//     @Override
//     public E get(int index) {
//         return underlyingList.get(index);
//     }

//     @Override
//     public int size() {
//         return underlyingList.size();
//     }

//     @Override
//     public boolean add(E e) {
//         Objects.checkIndex(index, size() + 1);
//         underlyingList.add(index, element);
//         fresh.set(false);
//     }

//     @Override
//     public void add(int index, E element) {
//         Objects.checkIndex(index, size() + 1);
//         // delegate to underlying list; it will throw NPE for null elements.
//         underlyingList.add(index, element);
//         fresh.set(false);
//     }

    /**
     * Adds all elements of the supplied collection at the given index.
     * <p>
     * The method follows the contract expected by the test suite:
     * <ul>
     *   <li>If {@code c} is {@code null} a {@link NullPointerException} is thrown.</li>
     *   <li>If the collection contains {@code null} a {@link NullPointerException}
     *       is thrown (the underlying {@code CopyOnWriteArrayList} already enforces this).</li>
     *   <li>If the collection is empty the method returns {@code false}
     *       but still marks the list as stale (i.e. {@code fresh = false}).</li>
     *   <li>If {@code c == this} (self‑addition) the snapshot taken before the
     *       modification is duplicated – this is achieved by copying the current
     *       contents into a temporary list.</li>
     *   <li>In all other cases the operation is delegated to the underlying list.</li>
     * </ul>
     *
     * @param index the insertion point, must be between {@code 0} and {@code size()}
     * @param c the collection to insert
     * @return {@code true} if the list changed as a result of the call
     */
//     @Override
//     public boolean addAll(int index, Collection<? extends E> c) {
//         Objects.requireNonNull(c, "Collection must not be null");
//         if (index < 0 || index > size()) {
//             throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size());
//         }
//         if (c.isEmpty()) {
//             fresh.set(false);
//             return false;
//         }
//         Collection<? extends E> toAdd = (c == this) ? new ArrayList<>(this) : c;
//         boolean result = underlyingList.addAll(index, toAdd);
//         fresh.set(false);
//         return result;
//     }

    /**
     * Returns a typed array containing the current snapshot.  The returned
     *  array is the same instance as long as the list has not been modified.
     */
//     @SuppressWarnings("unchecked")
//     public E[] asTypedArray() {
//         return (E[]) underlyingList.toArray();
//     }

//     @Override
//     public Object[] toArray() {
//         return underlyingList.toArray(a);
//     }

//     @Override
//     @SuppressWarnings("unchecked")
//     public <T> T[] toArray(T[] a) {
//         return underlyingList.toArray(a);
//     }

//     @Override
//     public E set(int index, E element) {
//         E old = underlyingList.set(index, element);
//         fresh.set(false);
//         return old;
//     }

//     @Override
//     public E remove(int index) {
//         boolean result = underlyingList.remove(o);
//         if (result) {
//             fresh.set(false);
//         }
//         return result;
//     }

//     @Override
//     public boolean remove(Object o) {
//         boolean result = underlyingList.remove(o);
//         if (result) {
//             fresh.set(false);
//         }
//         return result;
//     }

//     @Override
//     public void clear() {
//         underlyingList.clear();
//         fresh.set(false);
//     }
}