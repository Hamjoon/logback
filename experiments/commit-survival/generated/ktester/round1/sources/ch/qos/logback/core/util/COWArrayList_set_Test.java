package ch.qos.logback.core.util;

import java.util.concurrent.atomic.AtomicBoolean;
import java.lang.reflect.Array;
import java.util.AbstractList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.concurrent.CopyOnWriteArrayList;

// @ExtendWith(MockitoExtension.class)
// class COWArrayListSetTest extends AbstractList<E> implements List<E> {

    /**
     * Instance under test.
     */
    private COWArrayList<Integer> list;

    /**
     * The underlying CopyOnWriteArrayList that actually stores the data.
     */
//     private final CopyOnWriteArrayList<E> underlyingList;

    /**
     * Cached typed array view, returned by {@link #asTypedArray()}.
     */
//     private volatile E[] typedArray;

    /**
     * Flag indicating whether {@link #typedArray} reflects the current state of
     * {@link #underlyingList}.  It is {@code true} when the cached array is up‑to‑date,
     * {@code false} after any mutating operation.
     */
    private final AtomicBoolean fresh = new AtomicBoolean(true);

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh list for each test to avoid cross‑test interference.
        list = new COWArrayList<>(new Integer[0]);
    }

//     @AfterEach
    void teardownAfterEach() {
        list = null;
    }

    /**
     * Reads the private {@code fresh} flag via reflection.
     *
     * @return the current value of the {@code fresh} AtomicBoolean
     */
//     private boolean getFreshFlag(COWArrayList<?> cowList) {
//         return fresh;
//     }

    /**
     * Sets the private {@code fresh} flag via reflection.
     *
     * @param value value to set
     */
//     private void setFreshFlag(COWArrayList<?> cowList, boolean value) {
//         try {
//             Field f = COWArrayList.class.getDeclaredField("fresh");
//             f.setAccessible(true);
//             AtomicBoolean ab = (AtomicBoolean) f.get(cowList);
//             ab.set(value);
//         } catch (ReflectiveOperationException e) {
//             throw new AssertionError("Unable to set fresh flag", e);
//         }
//     }

//     private static Stream<Arguments> validSetProvider() {
//         return Stream.of(// description, index, newElement, expectedReturned, expectedListAfter, expectedFreshAfter
//         arguments("Replace element at a valid middle index", 1, 42, 2, new Integer[] { 1, 42, 3 }, false), arguments("Replace the first element", 0, 99, 1, new Integer[] { 99, 2, 3 }, false), arguments("Replace the last element with null", 2, null, 3, new Integer[] { 1, 2, null }, false), arguments("Replace element with the same value", 1, 2, 2, new Integer[] { 1, 2, 3 }, false), arguments("Replace a null element with a non‑null value", 0, 5, null, new Integer[] { 5, 2, 3 }, false));
//     }

//     private static Stream<Arguments> indexOutOfBoundsProvider() {
//         return Stream.of(arguments("Negative index", -1, 10, false), arguments("Index equal to size", 3, 10, false), arguments("Index far beyond size", 100, 10, false), arguments("Set after clear (empty list)", 0, 10, true));
//     }

    /**
     * Adds the element only if it is not already present.
     *
     * @param e element to add
     */
//     public void addIfAbsent(E e) {
//         underlyingList.addIfAbsent(e);
//         fresh.set(false);
//     }

//     @Test
//     void setReturnsPreviousElement() {
//         list.add(10);
//         list.add(20);
//         list.add(30);
//         Integer previous = list.set(1, 99);
//         assertEquals(20, previous, "set should return the element previously at the index");
//         assertEquals(99, list.get(1), "element at index 1 should be replaced with the new value");
//         assertEquals(3, list.size(), "size must remain unchanged after set");
//     }

//     @Test
//     void setUpdatesTypedArrayView() {
//         list.add(1);
//         list.add(2);
//         list.add(3);
//         list.set(0, 100);
//         Integer[] array = list.asTypedArray();
//         assertArrayEquals(new Integer[] { 100, 2, 3 }, array, "asTypedArray should reflect the modification performed by set");
//     }

//     @Test
//     void setThrowsIndexOutOfBoundsWhenNegativeIndex() {
//         list.add(5);
//         assertThrows(IndexOutOfBoundsException.class, () -> list.set(-1, 0), "set with a negative index must throw IndexOutOfBoundsException");
//     }

//     @Test
//     void setThrowsIndexOutOfBoundsWhenIndexEqualsSize() {
//         list.add(5);
//         list.add(6);
//         assertThrows(IndexOutOfBoundsException.class, () -> list.set(2, 0), "set with an index equal to size must throw IndexOutOfBoundsException");
//     }

//     @Test
//     void setOnEmptyListThrowsException() {
//         assertThrows(IndexOutOfBoundsException.class, () -> list.set(0, 42), "set on an empty list must throw IndexOutOfBoundsException");
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validSetProvider")
//     void validSetOperations(String description, int index, Integer element, Integer expectedReturn, Integer[] expectedList, Boolean expectedFreshAfter) {
//         // initialise list with [1,2,3]
//         list.add(1);
//         list.add(2);
//         list.add(3);
//         // adjust initial state for the "list contains null" case
//         if (description.contains("null")) {
//             list.set(0, null);
//         }
//         boolean freshBefore = getFreshFlag(list);
//         Integer returned = list.set(index, element);
//         assertEquals(expectedReturn, returned, "set should return the element previously at the given index");
//         assertArrayEquals(expectedList, list.toArray(), "list contents after set must match expected state");
//         assertEquals(3, list.size(), "size must stay unchanged after a successful set");
//         if (expectedFreshAfter != null) {
//             assertEquals(expectedFreshAfter, getFreshFlag(list), "fresh flag should be " + expectedFreshAfter + " after set");
//         } else {
//             assertFalse(getFreshFlag(list), "fresh flag should be false after modification");
//         }
//         if (freshBefore && expectedFreshAfter != null) {
//             assertTrue(freshBefore && !expectedFreshAfter, "fresh flag should transition from true to false");
//         }
//     }

//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("indexOutOfBoundsProvider")
//     void indexOutOfBoundsScenarios(String description, int index, Integer element, boolean clearBefore) {
//         if (!clearBefore) {
//             list.add(1);
//             list.add(2);
//             list.add(3);
//         } else {
//             list.add(1);
//             list.clear();
//         }
//         assertThrows(IndexOutOfBoundsException.class, () -> list.set(index, element), description);
//     }

//     @Test
//     void freshFlagBehaviour() {
//         list.add(1);
//         list.add(2);
//         list.add(3);
//         setFreshFlag(list, true);
//         assertTrue(getFreshFlag(list), "fresh flag should be true before set");
//         Integer previous = list.set(1, 55);
//         assertEquals(2, previous, "previous element should be returned");
//         assertFalse(getFreshFlag(list), "fresh flag must be false after set");
//     }

//     @Test
//     void asTypedArrayReflectsSetChange() {
//         list.add(1);
//         list.add(2);
//         list.add(3);
//         Integer returned = list.set(2, 99);
//         Integer[] typedArray = list.asTypedArray();
//         assertEquals(3, returned, "set should return the previous element");
//         assertArrayEquals(new Integer[] { 1, 2, 99 }, typedArray, "asTypedArray must contain the updated element");
//     }

//     @Override
//     public boolean add(E e) {
//         underlyingList.add(e);
//         fresh.set(false);
//         return true;
//     }

    @Override
    public void clear() {
        underlyingList.clear();
        fresh.set(false);
    }

//     @Override
//     public E set(int index, E element) {
//         // CopyOnWriteArrayList#set returns the previous element.
//         E previous = underlyingList.set(index, element);
//         // After a modification the cached typed array is no longer fresh.
//         fresh.set(false);
//         return previous;
//     }

//     @Override
//     public void add(int index, E element) {
//         underlyingList.add(index, element);
//         fresh.set(false);
//     }

//     @Override
//     public E remove(int index) {
//         E removed = underlyingList.remove(index);
//         fresh.set(false);
//         return removed;
//     }

    @Override
    public boolean remove(Object o) {
        boolean removed = underlyingList.remove(o);
        if (removed) {
            fresh.set(false);
        }
        return removed;
    }

//     @Override
//     public E get(int index) {
//         return underlyingList.get(index);
//     }

    @Override
    public int size() {
        return underlyingList.size();
    }

    @Override
    public boolean contains(Object o) {
        return underlyingList.contains(o);
    }

    @Override
    public int indexOf(Object o) {
        return underlyingList.indexOf(o);
    }

    @Override
    public int lastIndexOf(Object o) {
        return underlyingList.lastIndexOf(o);
    }

    @Override
    public Object[] toArray() {
        return underlyingList.toArray();
    }

    @SuppressWarnings("unchecked")
    @Override
    public <T> T[] toArray(T[] a) {
        return underlyingList.toArray(a);
    }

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
//     public List<E> subList(int fromIndex, int toIndex) {
//         return underlyingList.subList(fromIndex, toIndex);
//     }

    /**
     * Returns a typed array that reflects the current contents of the list.
     * The returned array is cached; as long as the list is not modified the
     * same array instance is returned, guaranteeing GC‑free reads.
     *
     * @return a typed array view of the list
     */
//     @SuppressWarnings("unchecked")
//     public E[] asTypedArray() {
//         if (!fresh.get()) {
//             // Ensure we have an array of the correct runtime component type.
//             // If the cached array is too small, CopyOnWriteArrayList#toArray will
//             // allocate a new one of the same component type.
//             typedArray = underlyingList.toArray(typedArray);
//             fresh.set(true);
//         }
//         return typedArray;
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         boolean changed = underlyingList.addAll(c);
//         if (changed) {
//             fresh.set(false);
//         }
//         return changed;
//     }

//     @Override
//     public boolean addAll(int index, Collection<? extends E> c) {
//         boolean changed = underlyingList.addAll(index, c);
//         if (changed) {
//             fresh.set(false);
//         }
//         return changed;
//     }

    @Override
    public boolean removeAll(Collection<?> c) {
        boolean changed = underlyingList.removeAll(c);
        if (changed) {
            fresh.set(false);
        }
        return changed;
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        boolean changed = underlyingList.retainAll(c);
        if (changed) {
            fresh.set(false);
        }
        return changed;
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