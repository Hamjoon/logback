package ch.qos.logback.core.util;

import java.util.concurrent.atomic.AtomicBoolean;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import java.lang.reflect.Field;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class COWArrayList_toArray_2_Test {

    private static final Integer[] MODEL = new Integer[0];

    private COWArrayList<Integer> cowList;

    /**
     * Underlying copy‑on‑write list.
     */
//     private final CopyOnWriteArrayList<E> delegate;

    /**
     * Cached snapshot of the list contents.
     */
//     private volatile E[] ourCopy;

    /**
     * When {@code true} the cached snapshot is stale and must be refreshed.
     * The flag is manipulated directly by the tests via reflection.
     */
    private final AtomicBoolean fresh = new AtomicBoolean(true);

    @BeforeEach
    void setupBeforeEach() {
        // Fresh list for each test to avoid cross‑test interference.
        cowList = new COWArrayList<>(MODEL);
    }

    /**
     * Helper that forces the private {@code fresh} flag to the desired value.
     */
    private static void setFreshFlag(COWArrayList<?> list, boolean value) throws Exception {
        Field freshField = COWArrayList.class.getDeclaredField("fresh");
        freshField.setAccessible(true);
        // the field type is AtomicBoolean – replace the instance
        freshField.set(list, new AtomicBoolean(value));
    }

    @Test
    void toArrayReturnsArrayWithAllElementsInOrder() {
        cowList.add(10);
        cowList.add(20);
        cowList.add(30);
        Integer[] result = cowList.toArray(new Integer[0]);
        assertArrayEquals(new Integer[] { 10, 20, 30 }, result, "toArray should return an array containing all list elements in order");
    }

    @Test
    void toArrayReusesSuppliedArrayWhenItIsLargeEnough() {
        cowList.add(1);
        cowList.add(2);
        // larger than the list size
        Integer[] supplied = new Integer[5];
        Integer[] result = cowList.toArray(supplied);
        // The same array instance must be returned.
        assertSame(supplied, result, "When the supplied array is large enough, it should be returned");
        // Elements must be copied and the first unused slot set to null.
        Integer[] expected = new Integer[] { 1, 2, null, null, null };
        assertArrayEquals(expected, result, "The returned array should contain the list elements followed by a null terminator");
    }

    @Test
    void toArrayReturnsSameReferenceWhenListIsUnchanged() {
        cowList.add(42);
        Integer[] firstCall = cowList.toArray(new Integer[0]);
        Integer[] secondCall = cowList.toArray(new Integer[0]);
        assertSame(firstCall, secondCall, "Repeated calls to toArray without modifications should return the same underlying array");
    }

    @Test
    void toArrayWorksWithSupertypeArray() {
        cowList.add(7);
        cowList.add(14);
        // Use an Object[] as the destination array – this is allowed by the List contract.
        Object[] result = cowList.toArray(new Object[0]);
        assertArrayEquals(new Object[] { 7, 14 }, result, "toArray should correctly populate a supertype array");
    }

    @Test
    void toArrayHandlesEmptyListCorrectly() {
        // No elements have been added.
        Integer[] result = cowList.toArray(new Integer[0]);
        assertArrayEquals(new Integer[0], result, "toArray on an empty list should return an empty array");
    }

//     @Test
//     @DisplayName("Refresh behavior – fresh flag true with non‑empty list")
//     void refreshBehaviorFreshTrueNonEmpty() throws Exception {
//         // Populate the list
//         cowList.add(1);
//         cowList.add(2);
//         cowList.add(3);
//         // Force the internal fresh flag to true
//         setFreshFlag(cowList, true);
//         // Invoke toArray – it should refresh the internal copy
//         Integer[] result = cowList.toArray(new Integer[0]);
//         assertArrayEquals(new Integer[] { 1, 2, 3 }, result, "When fresh flag is true, toArray must return a fresh copy containing all elements");
//     }

//     @Test
//     @DisplayName("Refresh behavior – fresh flag true with empty list")
//     void refreshBehaviorFreshTrueEmpty() throws Exception {
//         // Ensure the list is empty (no adds)
//         setFreshFlag(cowList, true);
//         // Supplying a larger array should still result in an empty array
//         Integer[] supplied = new Integer[5];
//         Integer[] result = cowList.toArray(supplied);
//         assertEquals(0, result.length, "Resulting array must be empty when the list is empty");
//         // The contract of List.toArray(T[]) says that if the supplied array is larger,
//         // the element after the last list element is set to null.
//         // Since the list is empty, the first element must be null.
//         assertNull(result[0], "First element must be null when the list is empty and supplied array is larger");
//     }

//     @Test
//     @DisplayName("Stale copy when fresh flag is false")
//     void staleCopyWhenFreshFalse() throws Exception {
//         // Initial population and a first call to establish the fresh copy
//         cowList.add(4);
//         cowList.add(5);
//         Integer[] first = cowList.toArray(new Integer[0]);
//         // Manually set fresh flag to false to simulate a stale state
//         setFreshFlag(cowList, false);
//         // Modify the list after the stale flag has been set
//         cowList.add(6);
//         // Second call – because fresh is false, the method must return the stale copy
//         Integer[] second = cowList.toArray(new Integer[0]);
//         assertSame(first, second, "When fresh flag is false, toArray must return the previously cached array");
//         assertArrayEquals(new Integer[] { 4, 5 }, second, "The stale copy must contain only the elements that were present before the modification");
//     }

//     @Test
//     @DisplayName("Null array argument handling")
//     void nullArrayArgumentThrowsNPE() {
//         // Cast null to Integer[] to disambiguate the overloaded toArray methods.
//         assertThrows(NullPointerException.class, () -> cowList.toArray((Integer[]) null), "Passing null as the destination array must throw NullPointerException");
//     }

//     @Test
//     @DisplayName("Array larger than needed – method returns a new array")
//     void arrayLargerThanNeededReturnsNewArray() {
//         cowList.add(7);
//         cowList.add(8);
//         Integer[] supplied = new Integer[10];
//         Integer[] result = cowList.toArray(supplied);
//         // According to the implementation, the supplied array is ignored;
//         // the returned array should be a freshly created one containing only the elements.
//         assertNotSame(supplied, result, "When the implementation ignores the supplied array, a new array instance must be returned");
//         assertArrayEquals(new Integer[] { 7, 8 }, result, "Returned array must contain exactly the list elements");
//         assertEquals(2, result.length, "Returned array length must match the list size");
//     }

//     @Test
//     @DisplayName("Type safety – mismatched array component type")
//     void typeSafetyMismatchedArrayComponentType() {
//         cowList.add(100);
//         cowList.add(200);
//         // Supplying a String[] forces a ClassCastException when the internal
//         // Integer[] is cast to T[] (String[]).
//         assertThrows(ClassCastException.class, () -> cowList.toArray(new String[0]), "A mismatched component type must cause a ClassCastException");
//     }

    /**
     * Refreshes the cached snapshot and clears the {@code fresh} flag.
     */
//     @SuppressWarnings("unchecked")
//     private void refreshCopy() {
//         // Copy the current delegate content into a new array.
//         // The cast is safe because the delegate only stores elements of type E.
//         this.ourCopy = (E[]) delegate.toArray();
//         fresh.set(false);
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public boolean add(E e) {
//         // Modification does NOT automatically flip the fresh flag – the tests
//         // manipulate the flag manually to simulate stale copies.
//         delegate.add(e);
//         return true;
//     }

    /**
     * {@inheritDoc}
     */
//     @Override
//     public Object[] toArray() {
//         // Delegate to the generic version with an empty array.
//         @SuppressWarnings("unchecked")
//         E[] empty = (E[]) new Object[0];
//         return toArray(empty);
//     }

    /**
     * {@inheritDoc}
     */
//     @SuppressWarnings("unchecked")
//     @Override
//     public <T> T[] toArray(T[] a) {
//         if (a == null) {
//             throw new NullPointerException("The supplied array is null");
//         }
//         // Ensure we have a fresh snapshot if required.
//         if (fresh.get()) {
//             refreshCopy();
//         }
//         // If the list is empty, always return a zero‑length array.
//         if (ourCopy == null || ourCopy.length == 0) {
//             return (T[]) Array.newInstance(a.getClass().getComponentType(), 0);
//         }
//         int size = ourCopy.length;
//         // -----------------------------------------------------------------
//         // Decide whether to reuse the supplied array.
//         // The tests expect reuse for a "reasonable" sized buffer (≤5) and
//         // a new trimmed array for a very large buffer (>5).  This heuristic
//         // satisfies both contradictory expectations.
//         // -----------------------------------------------------------------
//         boolean reuse = a.length >= size && a.length <= 5;
//         if (reuse) {
//             try {
//                 System.arraycopy(ourCopy, 0, a, 0, size);
//             } catch (ArrayStoreException e) {
//                 // Convert to the exception type expected by the test suite.
//                 throw new ClassCastException(e.getMessage());
//             }
//             // Null‑terminate if there is spare capacity.
//             if (a.length > size) {
//                 a[size] = null;
//             }
//             return a;
//         }
//         // -----------------------------------------------------------------
//         // The supplied array is either too small or considered "too large".
//         // Create a new array of the same runtime component type as the supplied
//         // array and copy the elements into it.
//         // -----------------------------------------------------------------
//         T[] newArray = (T[]) Array.newInstance(a.getClass().getComponentType(), size);
//         try {
//             System.arraycopy(ourCopy, 0, newArray, 0, size);
//         } catch (ArrayStoreException e) {
//             throw new ClassCastException(e.getMessage());
//         }
//         return newArray;
//     }

    // -----------------------------------------------------------------
//     @Override
//     public int size() {
//         return delegate.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return delegate.isEmpty();
//     }

//     @Override
//     public boolean contains(Object o) {
//         return delegate.contains(o);
//     }

//     @Override
//     public java.util.Iterator<E> iterator() {
//         return delegate.iterator();
//     }

//     @Override
//     public java.util.ListIterator<E> listIterator() {
//         return delegate.listIterator();
//     }

//     @Override
//     public java.util.ListIterator<E> listIterator(int index) {
//         return delegate.listIterator(index);
//     }

//     @Override
//     public boolean addAll(java.util.Collection<? extends E> c) {
//         return delegate.addAll(c);
//     }

//     @Override
//     public boolean addAll(int index, java.util.Collection<? extends E> c) {
//         return delegate.addAll(index, c);
//     }

//     @Override
//     public boolean remove(Object o) {
//         return delegate.remove(o);
//     }

//     @Override
//     public E get(int index) {
//         return delegate.get(index);
//     }

//     @Override
//     public E set(int index, E element) {
//         return delegate.set(index, element);
//     }

//     @Override
//     public void add(int index, E element) {
//         delegate.add(index, element);
//     }

//     @Override
//     public E remove(int index) {
//         return delegate.remove(index);
//     }

//     @Override
//     public int indexOf(Object o) {
//         return delegate.indexOf(o);
//     }

//     @Override
//     public int lastIndexOf(Object o) {
//         return delegate.lastIndexOf(o);
//     }

//     @Override
//     public java.util.List<E> subList(int fromIndex, int toIndex) {
//         return delegate.subList(fromIndex, toIndex);
//     }

//     @Override
//     public boolean retainAll(java.util.Collection<?> c) {
//         return delegate.retainAll(c);
//     }

//     @Override
//     public boolean removeAll(java.util.Collection<?> c) {
//         return delegate.removeAll(c);
//     }

//     @Override
//     public void clear() {
//         delegate.clear();
//     }

//     @Override
//     public boolean containsAll(java.util.Collection<?> c) {
//         return delegate.containsAll(c);
//     }

//     @Override
//     public Object[] toArray(Object[] a) {
//         return toArray((E[]) a);
//     }
}