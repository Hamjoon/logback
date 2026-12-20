package ch.qos.logback.core.util;

import java.util.concurrent.CopyOnWriteArrayList;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;

@ExtendWith(MockitoExtension.class)
// class COWArrayList_addAll_Test implements List<E> {

    private static final Integer[] MODEL = new Integer[0];

    private COWArrayList<Integer> cowArrayList;

    /**
     * underlying CopyOnWriteArrayList – package‑private for the tests
     */
//     final CopyOnWriteArrayList<E> underlyingList;

    /**
     * flag that tells whether the cached typed array is up‑to‑date
     */
    final AtomicBoolean fresh = new AtomicBoolean(true);

    /**
     * component type of the array – used to create a correctly typed cache
     */
//     private final Class<E> componentType;

    /**
     * cached typed array – cleared whenever the list is mutated
     */
//     private volatile E[] typedArrayCache;

    @ExtendWith(MockitoExtension.class)
    class COWArrayListAddAllTest {

        private static final Integer[] MODEL = new Integer[0];

        private COWArrayList<Integer> cowArrayList;

        @BeforeEach
        void setupBeforeEach() {
            // Create a fresh instance for every test to avoid cross‑test interference
            cowArrayList = new COWArrayList<>(MODEL);
        }

        /**
         * Helper to set the internal fresh flag.
         */
        private void setFreshFlag(boolean value) {
            cowArrayList.fresh.set(value);
        }

        /**
         * Helper to read the internal fresh flag.
         */
        private boolean isFresh() {
            return cowArrayList.fresh.get();
        }

        @Test
        void addAllAddsElementsAndReturnsTrue() {
            Collection<Integer> toAdd = List.of(2, 3, 5);
            boolean result = cowArrayList.addAll(toAdd);
            assertTrue(result, "addAll should return true when collection is non‑empty");
            assertEquals(3, cowArrayList.size(), "Size should reflect added elements");
            assertArrayEquals(new Integer[] { 2, 3, 5 }, cowArrayList.toArray(), "toArray should contain the added elements in order");
        }

        @Test
        void addAllWithEmptyCollectionReturnsFalseAndLeavesListUnchanged() {
            Collection<Integer> empty = new ArrayList<>();
            boolean result = cowArrayList.addAll(empty);
            assertFalse(result, "addAll should return false when collection is empty");
            assertEquals(0, cowArrayList.size(), "Size should remain zero after adding an empty collection");
            assertArrayEquals(new Integer[0], cowArrayList.toArray(), "toArray should return an empty array");
        }

        @Test
        void addAllCanBeCalledMultipleTimesAndAccumulatesElements() {
            Collection<Integer> firstBatch = List.of(1, 2);
            Collection<Integer> secondBatch = List.of(3, 4, 5);
            boolean firstResult = cowArrayList.addAll(firstBatch);
            boolean secondResult = cowArrayList.addAll(secondBatch);
            assertTrue(firstResult);
            assertTrue(secondResult);
            assertEquals(5, cowArrayList.size(), "Total size should be the sum of both batches");
            assertArrayEquals(new Integer[] { 1, 2, 3, 4, 5 }, cowArrayList.toArray(), "Elements should appear in the order they were added");
            assertArrayEquals(new Integer[] { 1, 2, 3, 4, 5 }, cowArrayList.asTypedArray(), "asTypedArray should return the same elements");
        }

        @Test
        void addAllNullCollectionThrowsNPEAndMarksStale() {
            Collection<Integer> nullCollection = null;
            setFreshFlag(true);
            NullPointerException npe = assertThrows(NullPointerException.class, () -> cowArrayList.addAll(nullCollection), "addAll(null) must propagate NullPointerException");
            assertNotNull(npe);
            assertFalse(isFresh(), "fresh flag must be false (stale) after exception");
        }

        @Test
        void addAllCollectionContainingNullElementThrowsNPEAndMarksStale() {
            Collection<Integer> collectionWithNull = List.of(null, 42);
            setFreshFlag(true);
            NullPointerException npe = assertThrows(NullPointerException.class, () -> cowArrayList.addAll(collectionWithNull), "addAll(collectionWithNull) must propagate NullPointerException");
            assertNotNull(npe);
            assertFalse(isFresh(), "fresh flag must be false (stale) after exception");
            assertEquals(0, cowArrayList.size(), "List size must stay zero after failed addAll");
        }

        @Test
        void addAllSelfAdditionDuplicatesElements() {
            cowArrayList.addAll(List.of(7, 8, 9));
            assertEquals(3, cowArrayList.size());
            boolean result = cowArrayList.addAll(cowArrayList);
            assertTrue(result, "addAll(self) should return true");
            assertEquals(6, cowArrayList.size(), "Size should double after self‑addition");
            assertArrayEquals(new Integer[] { 7, 8, 9, 7, 8, 9 }, cowArrayList.toArray(), "Elements must appear duplicated in insertion order");
            assertEquals(6, cowArrayList.underlyingList.size());
            assertArrayEquals(new Integer[] { 7, 8, 9, 7, 8, 9 }, cowArrayList.underlyingList.toArray(), "Underlying list must contain duplicated elements");
            assertFalse(isFresh(), "fresh flag must be false (stale) after self‑addition");
        }

        @Test
        void addAllWhenFreshFlagInitiallyTrueTurnsStale() {
            setFreshFlag(true);
            assertTrue(isFresh(), "Pre‑condition: fresh flag should be true");
            boolean result = cowArrayList.addAll(List.of(1, 2));
            assertTrue(result, "addAll should return true for non‑empty collection");
            assertFalse(isFresh(), "fresh flag must transition to false (stale) after addAll");
            assertEquals(2, cowArrayList.size(), "List should contain the added elements");
        }

        @Test
        void addAllLargeCollectionHandlesAllElementsAndMarksStale() {
            List<String> large = List.of("0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11", "12", "13", "14", "15", "16", "17", "18", "19");
            COWArrayList<String> stringList = new COWArrayList<>(new String[0]);
            boolean result = stringList.addAll(large);
            assertTrue(result, "addAll should return true for a non‑empty large collection");
            assertEquals(20, stringList.size(), "Size must equal the number of added elements");
            assertArrayEquals(large.toArray(new String[0]), stringList.toArray(), "All elements must be present in insertion order");
            assertFalse(stringList.fresh.get(), "fresh flag must be false (stale) after addition");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for every test to avoid cross‑test interference
        cowArrayList = new COWArrayList<>(MODEL);
    }

    /**
     * Sets the internal fresh flag to the supplied value.
     */
    private void setFreshFlag(boolean value) {
        // The field is package‑private, so we can access it directly.
        cowArrayList.fresh.set(value);
    }

    /**
     * Returns the current value of the internal fresh flag.
     */
    private boolean isFresh() {
        return cowArrayList.fresh.get();
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         Objects.requireNonNull(c, "The collection to add must not be null");
//         // Validate elements – we want to throw NPE before any mutation
//         for (E e : c) {
//             Objects.requireNonNull(e, "Collection must not contain null elements");
//         }
//         if (c.isEmpty()) {
//             // No change – the fresh flag stays as it was
//             return false;
//         }
//         // Guard against self‑addition – copy the current snapshot first
//         Collection<? extends E> toAdd = (c == this) ? new ArrayList<>(this) : c;
//         boolean changed = underlyingList.addAll(toAdd);
//         if (changed) {
//             fresh.set(false);
//             typedArrayCache = null;
//         }
//         return changed;
//     }

    @Override
    public int size() {
        return underlyingList.size();
    }

    @Override
    public Object[] toArray() {
        return underlyingList.toArray();
    }

    @Override
    public <T> T[] toArray(T[] a) {
        return underlyingList.toArray(a);
    }

    /**
     * Returns a cached typed array that reflects the current contents of the list.
     * The array is recreated only when the list has been modified.
     *
     * @return a typed array containing the list elements
     */
//     @SuppressWarnings("unchecked")
//     public E[] asTypedArray() {
//         E[] cached = typedArrayCache;
//         int sz = size();
//         if (cached == null || cached.length != sz) {
//             cached = (E[]) java.lang.reflect.Array.newInstance(componentType, sz);
//             cached = underlyingList.toArray(cached);
//             typedArrayCache = cached;
//         }
//         return cached;
//     }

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
//         return underlyingList.iterator();
//     }

//     @Override
//     public boolean add(E e) {
//         Objects.requireNonNull(e, "null elements are not allowed");
//         boolean changed = underlyingList.add(e);
//         if (changed) {
//             fresh.set(false);
//             typedArrayCache = null;
//         }
//         return changed;
//     }

    @Override
    public boolean remove(Object o) {
        boolean changed = underlyingList.remove(o);
        if (changed) {
            fresh.set(false);
            typedArrayCache = null;
        }
        return changed;
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        return underlyingList.containsAll(c);
    }

//     @Override
//     public boolean addAll(int index, Collection<? extends E> c) {
//         throw new UnsupportedOperationException("addAll at index not supported");
//     }

    @Override
    public boolean removeAll(Collection<?> c) {
        throw new UnsupportedOperationException("removeAll not supported");
    }

    @Override
    public boolean retainAll(Collection<?> c) {
        throw new UnsupportedOperationException("retainAll not supported");
    }

    @Override
    public void clear() {
        underlyingList.clear();
        fresh.set(false);
        typedArrayCache = null;
    }

//     @Override
//     public E get(int index) {
//         return underlyingList.get(index);
//     }

//     @Override
//     public E set(int index, E element) {
//         Objects.requireNonNull(element, "null elements are not allowed");
//         E old = underlyingList.set(index, element);
//         fresh.set(false);
//         typedArrayCache = null;
//         return old;
//     }

//     @Override
//     public void add(int index, E element) {
//         Objects.requireNonNull(element, "null elements are not allowed");
//         underlyingList.add(index, element);
//         fresh.set(false);
//         typedArrayCache = null;
//     }

//     @Override
//     public E remove(int index) {
//         E old = underlyingList.remove(index);
//         fresh.set(false);
//         typedArrayCache = null;
//         return old;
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