package ch.qos.logback.core.util;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.ListIterator;
import java.util.Collection;
import java.util.Iterator;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.DisplayName;

class COWArrayList_clear_Test {

    private Integer[] model;

    private COWArrayList<Integer> cowaList;

    /**
     * The underlying CopyOnWriteArrayList.
     */
//     private final CopyOnWriteArrayList<E> underlyingList;

    /**
     * Indicates whether the list has been modified since the last
     * {@code clear()}.  The tests access this field via reflection,
     * therefore the exact name and type must be preserved.
     */
    private final AtomicBoolean fresh;

    @BeforeEach
    void setupBeforeEach() {
        // each test gets a fresh list instance
        model = new Integer[0];
        cowaList = new COWArrayList<>(model);
    }

    @AfterEach
    void teardownAfterEach() {
        cowaList = null;
        model = null;
    }

    /* --------------------------------------------------------------------- */
    private static AtomicBoolean getFreshFlag(COWArrayList<?> list) throws Exception {
        Field f = COWArrayList.class.getDeclaredField("fresh");
        f.setAccessible(true);
        return (AtomicBoolean) f.get(list);
    }

    private static CopyOnWriteArrayList<?> getUnderlyingList(COWArrayList<?> list) throws Exception {
        Field f = COWArrayList.class.getDeclaredField("underlyingList");
        f.setAccessible(true);
        return (CopyOnWriteArrayList<?>) f.get(list);
    }

//     public void addIfAbsent(E e) {
//         underlyingList.addIfAbsent(e);
//         fresh.set(true);
//     }

    @Test
    void clearEmptiesList() {
        cowaList.add(10);
        cowaList.add(20);
        assertEquals(2, cowaList.size(), "pre‑condition: list should contain two elements");
        cowaList.clear();
        assertTrue(cowaList.isEmpty(), "list should be empty after clear()");
        assertEquals(0, cowaList.size(), "size should be zero after clear()");
        assertArrayEquals(new Integer[0], cowaList.toArray(), "toArray should return an empty array");
        assertArrayEquals(new Integer[0], cowaList.asTypedArray(), "asTypedArray should return an empty array");
    }

    @Test
    void clearOnAlreadyEmptyListDoesNotThrow() {
        cowaList.clear();
        assertTrue(cowaList.isEmpty(), "list should remain empty after clear()");
        assertEquals(0, cowaList.size(), "size should stay zero");
        assertArrayEquals(new Integer[0], cowaList.toArray(), "toArray should still be empty");
    }

    @Test
    void clearThenAddWorksAsExpected() {
        cowaList.add(1);
        cowaList.add(2);
        cowaList.clear();
        assertTrue(cowaList.isEmpty(), "list should be empty after clear()");
        cowaList.add(3);
        cowaList.add(4);
        assertEquals(2, cowaList.size(), "size should reflect newly added elements");
        assertArrayEquals(new Integer[] { 3, 4 }, cowaList.toArray(), "toArray should contain the new elements");
        assertArrayEquals(new Integer[] { 3, 4 }, cowaList.asTypedArray(), "asTypedArray should contain the new elements");
    }

    @Test
    @DisplayName("clear() on a newly created empty list")
    void clearOnNewEmptyList() throws Exception {
        assertTrue(cowaList.isEmpty());
        assertEquals(0, cowaList.size());
        cowaList.clear();
        assertTrue(cowaList.isEmpty(), "list should stay empty after clear()");
        assertEquals(0, cowaList.size(), "size must be zero after clear()");
        assertArrayEquals(new Integer[0], cowaList.toArray(), "toArray must be empty");
        assertArrayEquals(new Integer[0], cowaList.asTypedArray(), "asTypedArray must be empty");
        assertFalse(getFreshFlag(cowaList).get(), "fresh flag must be false after clear()");
        assertTrue(getUnderlyingList(cowaList).isEmpty(), "underlying CopyOnWriteArrayList must be empty");
    }

    @Test
    @DisplayName("clear() on a populated list removes all elements")
    void clearOnPopulatedList() throws Exception {
        cowaList.add(1);
        cowaList.add(2);
        cowaList.add(3);
        assertEquals(3, cowaList.size());
        assertTrue(getFreshFlag(cowaList).get(), "fresh should be true after modifications");
        cowaList.clear();
        assertTrue(cowaList.isEmpty(), "list must be empty after clear()");
        assertEquals(0, cowaList.size(), "size must be zero after clear()");
        assertArrayEquals(new Integer[0], cowaList.toArray());
        assertArrayEquals(new Integer[0], cowaList.asTypedArray());
        assertFalse(getFreshFlag(cowaList).get(), "fresh must be false after clear()");
        assertTrue(getUnderlyingList(cowaList).isEmpty(), "underlying list must be empty");
    }

    @Test
    @DisplayName("clear() invoked twice in a row behaves as a no‑op the second time")
    void clearTwiceInRow() throws Exception {
        cowaList.add(10);
        cowaList.add(20);
        cowaList.clear();
        boolean freshAfterFirst = getFreshFlag(cowaList).get();
        boolean underlyingEmptyAfterFirst = getUnderlyingList(cowaList).isEmpty();
        cowaList.clear();
        assertTrue(cowaList.isEmpty());
        assertEquals(0, cowaList.size());
        assertFalse(getFreshFlag(cowaList).get(), "fresh must stay false after second clear()");
        assertTrue(getUnderlyingList(cowaList).isEmpty(), "underlying list must stay empty");
        assertFalse(freshAfterFirst, "fresh should already be false after first clear");
        assertTrue(underlyingEmptyAfterFirst, "underlying list should already be empty after first clear");
    }

    @Test
    @DisplayName("clear() after adding null elements")
    void clearAfterAddingNulls() throws Exception {
        cowaList.add(5);
        cowaList.add(null);
        cowaList.add(7);
        assertEquals(3, cowaList.size());
        assertTrue(cowaList.contains(null), "list must contain null before clear()");
        cowaList.clear();
        assertTrue(cowaList.isEmpty());
        assertEquals(0, cowaList.size());
        assertFalse(cowaList.contains(null), "null must not be present after clear()");
        assertFalse(getFreshFlag(cowaList).get(), "fresh must be false after clear()");
        assertTrue(getUnderlyingList(cowaList).isEmpty(), "underlying list must be empty");
    }

    @Test
    @DisplayName("clear() then add restores freshness")
    void clearThenAddRestoresFreshness() throws Exception {
        cowaList.add(42);
        cowaList.clear();
        assertFalse(getFreshFlag(cowaList).get(), "fresh must be false after clear()");
        assertEquals(0, cowaList.size());
        cowaList.add(99);
        assertTrue(getFreshFlag(cowaList).get(), "fresh must become true after a subsequent add()");
        assertEquals(1, cowaList.size());
        assertFalse(getUnderlyingList(cowaList).isEmpty(), "underlying list must contain the newly added element");
    }

    @Test
    @DisplayName("clear() on a large list (10 000 elements)")
    void clearLargeList() throws Exception {
        final int COUNT = 10_000;
        for (int i = 0; i < COUNT; i++) {
            cowaList.add(i);
        }
        assertEquals(COUNT, cowaList.size(), "pre‑condition: list should contain 10 000 elements");
        assertTrue(getFreshFlag(cowaList).get(), "fresh should be true after bulk add");
        cowaList.clear();
        assertTrue(cowaList.isEmpty(), "list must be empty after clear()");
        assertEquals(0, cowaList.size(), "size must be zero after clear()");
        assertFalse(getFreshFlag(cowaList).get(), "fresh must be false after clear()");
        assertTrue(getUnderlyingList(cowaList).isEmpty(), "underlying list must be empty after clear()");
    }

    @Test
    @DisplayName("clear() does not throw when another thread iterates concurrently")
    void clearDuringConcurrentIteration() throws Exception {
        for (int i = 0; i < 5; i++) {
            cowaList.add(i);
        }
        assertEquals(5, cowaList.size());
        CountDownLatch iteratorReady = new CountDownLatch(1);
        CountDownLatch clearDone = new CountDownLatch(1);
        List<Integer> iterated = Collections.synchronizedList(new ArrayList<>());
        Thread iteratorThread = new Thread(() -> {
            Iterator<Integer> it = cowaList.iterator();
            iteratorReady.countDown();
            while (it.hasNext()) {
                iterated.add(it.next());
                try {
                    Thread.sleep(10);
                } catch (InterruptedException ignored) {
                }
            }
            clearDone.countDown();
        });
        iteratorThread.start();
        assertTrue(iteratorReady.await(1, TimeUnit.SECONDS), "iterator thread should start quickly");
        assertDoesNotThrow(() -> cowaList.clear(), "clear() must not throw even when another thread holds an iterator");
        assertTrue(clearDone.await(2, TimeUnit.SECONDS), "iterator thread should finish after clear");
        assertEquals(List.of(0, 1, 2, 3, 4), iterated, "iterator obtained before clear() must return original elements");
        assertTrue(cowaList.isEmpty(), "list must be empty after clear()");
        assertFalse(getFreshFlag(cowaList).get(), "fresh must be false after clear()");
    }

    @Test
    @DisplayName("iterator obtained before clear() retains snapshot after clear()")
    void iteratorSnapshotAfterClear() throws Exception {
        cowaList.add(100);
        cowaList.add(200);
        cowaList.add(300);
        Iterator<Integer> snapshotIt = cowaList.iterator();
        cowaList.clear();
        List<Integer> collected = new ArrayList<>();
        snapshotIt.forEachRemaining(collected::add);
        assertEquals(List.of(100, 200, 300), collected, "snapshot iterator must retain elements after clear()");
        assertTrue(cowaList.isEmpty(), "list must be empty after clear()");
        assertFalse(getFreshFlag(cowaList).get(), "fresh must be false after clear()");
        assertTrue(getUnderlyingList(cowaList).isEmpty(), "underlying list must be empty after clear()");
    }

//     @Override
//     public boolean add(E e) {
//         boolean added = underlyingList.add(e);
//         if (added) {
//             fresh.set(true);
//         }
//         return added;
//     }

//     @Override
//     public void add(int index, E element) {
//         underlyingList.add(index, element);
//         fresh.set(true);
//     }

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

//     @Override
//     public E set(int index, E element) {
//         E old = underlyingList.set(index, element);
//         fresh.set(true);
//         return old;
//     }

//     @Override
//     public void clear() {
//         underlyingList.clear();
//         fresh.set(false);
//     }

//     @Override
//     public int size() {
//         return underlyingList.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return underlyingList.isEmpty();
//     }

//     @Override
//     public boolean contains(Object o) {
//         return underlyingList.contains(o);
//     }

//     @Override
//     public Iterator<E> iterator() {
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
//     public Object[] toArray() {
//         return underlyingList.toArray();
//     }

//     @SuppressWarnings("unchecked")
//     public E[] asTypedArray() {
//         // The runtime type of the returned array is Object[]; this is
//         // sufficient for the test suite which only checks element values.
//         return underlyingList.toArray((E[]) new Object[underlyingList.size()]);
//     }

//     @Override
//     public <T> T[] toArray(T[] a) {
//         return underlyingList.toArray(a);
//     }

//     @Override
//     public boolean remove(Object o) {
//         return underlyingList.remove(o);
//     }

//     @Override
//     public E remove(int index) {
//         return underlyingList.remove(index);
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         return underlyingList.containsAll(c);
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         return underlyingList.removeAll(c);
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         return underlyingList.retainAll(c);
//     }

//     @Override
//     public E get(int index) {
//         return underlyingList.get(index);
//     }

//     @Override
//     public int indexOf(Object o) {
//         return underlyingList.indexOf(o);
//     }

//     @Override
//     public int lastIndexOf(Object o) {
//         return underlyingList.lastIndexOf(o);
//     }

//     @Override
//     public List<E> subList(int fromIndex, int toIndex) {
//         return underlyingList.subList(fromIndex, toIndex);
//     }

    @Override
    public boolean equals(Object o) {
        return underlyingList.equals(o);
    }

    @Override
    public int hashCode() {
        return underlyingList.hashCode();
    }
}