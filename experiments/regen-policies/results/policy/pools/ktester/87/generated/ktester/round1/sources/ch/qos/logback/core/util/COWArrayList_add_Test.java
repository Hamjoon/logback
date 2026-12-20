package ch.qos.logback.core.util;

import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

class COWArrayList_add_Test {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> list;

    /**
     * underlying CopyOnWriteArrayList
     */
//     private final CopyOnWriteArrayList<E> underlyingList;

    /**
     * Flag indicating whether the cached typed array view is still fresh.
     * <p>
     * The flag is {@code true} when the list has never been modified or after a
     * {@code clear()} operation. Any mutating operation (add, remove, etc.)
     * sets the flag to {@code false} and discards the cached array.
     * </p>
     */
    private final AtomicBoolean fresh = new AtomicBoolean(true);

    /**
     * Cached typed array view – may be {@code null} when stale
     */
    @SuppressWarnings("unchecked")
//     private volatile E[] typedArray = (E[]) new Object[0];

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh list for each test to avoid cross‑test interference
        list = new COWArrayList<>(EMPTY_MODEL);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicit cleanup is not required; the list will be garbage‑collected
        list = null;
    }

    /* --------------------------------------------------------------------- */
    private static boolean isFresh(COWArrayList<?> list) {
        try {
            var field = COWArrayList.class.getDeclaredField("fresh");
            field.setAccessible(true);
            AtomicBoolean fresh = (AtomicBoolean) field.get(list);
            return fresh.get();
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to access fresh flag", e);
        }
    }

    /**
     * Returns the {@link AtomicBoolean} used by the tests (via reflection).
     */
    public AtomicBoolean getFreshFlag() {
        return fresh;
    }

    /**
     * Adds the element if it is not already present.
     *
     * @param e element to add
     */
//     public void addIfAbsent(E e) {
//         underlyingList.addIfAbsent(e);
//         // The underlying list may have changed; treat it as a mutation.
//         fresh.set(false);
//         typedArray = null;
//     }

    @Test
    void addShouldReturnTrueAndIncreaseSize() {
        Integer element = 42;
        boolean result = list.add(element);
        assertTrue(result, "add(E) should return true when the element is added");
        assertEquals(1, list.size(), "size() should reflect the added element");
        assertArrayEquals(new Integer[] { element }, list.toArray(), "toArray() should contain the newly added element");
        assertFalse(isFresh(list), "fresh flag must be false after a successful add");
    }

    @Test
    void addMultipleElementsPreservesOrder() {
        Integer first = 1;
        Integer second = 2;
        Integer third = 3;
        list.add(first);
        list.add(second);
        list.add(third);
        assertEquals(3, list.size(), "size() should be 3 after adding three elements");
        assertArrayEquals(new Integer[] { first, second, third }, list.toArray(), "Elements should be stored in insertion order");
        assertFalse(isFresh(list), "fresh flag must be false after multiple adds");
    }

    @Test
    void addNullShouldThrowNullPointerException() {
        Integer nullElement = null;
        assertThrows(NullPointerException.class, () -> list.add(nullElement), "add(null) is expected to throw NullPointerException because the underlying CopyOnWriteArrayList does not permit nulls");
        assertEquals(0, list.size(), "size must stay 0 after failed add");
        assertTrue(isFresh(list), "fresh flag should stay true when add fails");
    }

    @Test
    void addShouldUpdateTypedArrayView() {
        Integer element = 7;
        list.add(element);
        Integer[] typedArray = list.asTypedArray();
        assertNotNull(typedArray, "asTypedArray() should never return null");
        assertArrayEquals(new Integer[] { element }, typedArray, "Typed array view should reflect the added element");
        assertFalse(isFresh(list), "fresh flag must be false after add");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] add({0}) → true, size={1}")
    @CsvSource({ "'first', 1", "'second', 2" })
    void addNormalAdditions(String elementStr, int expectedSize) {
        // Convert the string to an Integer (the list is typed Integer)
        Integer element = Integer.valueOf(elementStr.replaceAll("[^0-9-]", ""));
        boolean result = list.add(element);
        assertTrue(result, "add(E) must return true for a non‑null element");
        assertEquals(expectedSize, list.size(), "size should be " + expectedSize + " after adding element '" + elementStr + "'");
        assertFalse(isFresh(list), "fresh flag must be false after add");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addAfterClear() {
        list.add(99);
        list.clear();
        assertEquals(0, list.size(), "list must be empty after clear()");
        assertTrue(isFresh(list), "fresh flag should be true after clear (list is fresh again)");
        boolean result = list.add(123);
        assertTrue(result, "add after clear must return true");
        assertEquals(1, list.size(), "size must be 1 after adding post‑clear");
        assertFalse(isFresh(list), "fresh flag must be false after the add");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void addToLargePrepopulatedList() {
        for (int i = 0; i < 1000; i++) {
            list.add(i);
        }
        assertEquals(1000, list.size(), "pre‑population must result in size 1000");
        assertFalse(isFresh(list), "fresh flag should already be false after pre‑population");
        boolean result = list.add(1000);
        assertTrue(result, "add should succeed for the 1001st element");
        assertEquals(1001, list.size(), "size must be 1001 after the addition");
        assertFalse(isFresh(list), "fresh flag must remain false after the add");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void sequentialAddsVerifyFreshFlagStaysFalse() {
        assertTrue(list.add(1), "first add should return true");
        assertEquals(1, list.size(), "size after first add");
        assertFalse(isFresh(list), "fresh flag must be false after first add");
        assertTrue(list.add(2), "second add should return true");
        assertEquals(2, list.size(), "size after second add");
        assertFalse(isFresh(list), "fresh flag must stay false after second add");
        assertTrue(list.add(3), "third add should return true");
        assertEquals(3, list.size(), "size after third add");
        assertFalse(isFresh(list), "fresh flag must stay false after third add");
    }

    /**
     * Returns a GC‑free typed array view of the current list contents.
     */
//     @SuppressWarnings("unchecked")
//     public E[] asTypedArray() {
//         // If we already have a cached array, return it.
//         if (typedArray != null && typedArray.length == underlyingList.size()) {
//             // defensive copy for callers
//             return typedArray.clone();
//         }
//         // Otherwise create a fresh snapshot and cache it.
//         typedArray = underlyingList.toArray((E[]) new Object[underlyingList.size()]);
//         // The snapshot itself does not change the fresh flag.
//         return typedArray.clone();
//     }

//     @Override
//     public boolean add(E e) {
//         // Delegates to the underlying CopyOnWriteArrayList which throws NPE for null.
//         boolean result = underlyingList.add(e);
//         if (result) {
//             // Invalidate cached view and mark the list as not fresh.
//             fresh.set(false);
//             typedArray = null;
//         }
//         return result;
//     }

//     @Override
//     public void add(int index, E element) {
//         underlyingList.add(index, element);
//         fresh.set(false);
//         typedArray = null;
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean result = underlyingList.addAll(c);
//         if (result) {
//             fresh.set(false);
//             typedArray = null;
//         }
//         return result;
//     }

//     @Override
//     public boolean addAll(int index, Collection<? extends E> c) {
//         boolean result = underlyingList.addAll(index, c);
//         if (result) {
//             fresh.set(false);
//             typedArray = null;
//         }
//         return result;
//     }

//     @Override
//     public void clear() {
//         underlyingList.clear();
//         // After a clear the list is considered fresh again.
//         fresh.set(true);
//         typedArray = (E[]) new Object[0];
//     }

//     @Override
//     public boolean remove(Object o) {
//         boolean result = underlyingList.remove(o);
//         if (result) {
//             fresh.set(false);
//             typedArray = null;
//         }
//         return result;
//     }

//     @Override
//     public E remove(int index) {
//         E result = underlyingList.remove(index);
//         fresh.set(false);
//         typedArray = null;
//         return result;
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         boolean result = underlyingList.removeAll(c);
//         if (result) {
//             fresh.set(false);
//             typedArray = null;
//         }
//         return result;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         boolean result = underlyingList.retainAll(c);
//         if (result) {
//             fresh.set(false);
//             typedArray = null;
//         }
//         return result;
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
//     public Object[] toArray() {
//         return underlyingList.toArray();
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public <T> T[] toArray(T[] a) {
//         return underlyingList.toArray(a);
//     }

//     @Override
//     public E get(int index) {
//         return underlyingList.get(index);
//     }

//     @Override
//     public E set(int index, E element) {
//         E previous = underlyingList.set(index, element);
//         fresh.set(false);
//         typedArray = null;
//         return previous;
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
//     public ListIterator<E> listIterator() {
//         return underlyingList.listIterator();
//     }

//     @Override
//     public ListIterator<E> listIterator(int index) {
//         return underlyingList.listIterator(index);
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

    @Override
    public String toString() {
        return underlyingList.toString();
    }
}