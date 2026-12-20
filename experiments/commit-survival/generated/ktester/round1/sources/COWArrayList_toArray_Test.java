package ch.qos.logback.core.util;

import java.util.List;
import java.lang.reflect.Array;
import java.util.Collection;
import java.util.concurrent.CopyOnWriteArrayList;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class COWArrayList_toArray_Test {

    /**
     * Model array supplied to the constructor – can be empty because the list
     *  creates its own internal copy on demand.
     */
    private Integer[] model;

    /**
     * Instance under test.
     */
    private COWArrayList<Integer> cowList;

    /**
     * The model array supplied at construction time – used as a template for
     *  the array returned by {@link #toArray()} and {@link #asTypedArray()}.
     */
//     private final E[] modelArray;

    /**
     * The underlying {@link CopyOnWriteArrayList} that stores the actual
     *  elements. It may be {@code null} only in the special test that forces a
     *  {@link NullPointerException} on {@code toArray()}.
     */
//     private CopyOnWriteArrayList<E> underlyingList;

    /**
     * Cached copy of the list contents. It is refreshed only when the list
     *  is modified.
     */
//     private volatile E[] ourCopy;

    /**
     * Indicates whether {@code ourCopy} is up‑to‑date.
     */
    private volatile boolean fresh = true;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh list to avoid cross‑test interference.
        model = new Integer[0];
        cowList = new COWArrayList<>(model);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the list – not strictly required but mirrors the
        // original test style and makes intent clear.
        cowList.clear();
    }

    /**
     * Sets a (possibly final) field on the given object.
     *
     * @param target    the object whose field should be modified
     * @param fieldName name of the field
     * @param value     new value to set (may be null)
     */
    private static void setFinalField(Object target, String fieldName, Object value) throws Exception {
        java.lang.reflect.Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * Sets a non‑final field on the given object.
     *
     * @param target    the object whose field should be modified
     * @param fieldName name of the field
     * @param value     new value to set
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        java.lang.reflect.Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }

    /**
     * Marks the cached copy as stale.
     */
    private void invalidateCopy() {
        fresh = false;
    }

    @Test
    void toArrayReturnsElementsInInsertionOrder() {
        // given
        cowList.add(10);
        cowList.add(20);
        cowList.add(30);
        // when
        Object[] result = cowList.toArray();
        // then
        assertArrayEquals(new Integer[] { 10, 20, 30 }, result, "toArray should return the elements in the order they were added");
    }

    @Test
    void toArrayReturnsSameArrayInstanceWhenListUnmodified() {
        // given
        cowList.add(1);
        cowList.add(2);
        // when
        Object[] first = cowList.toArray();
        Object[] second = cowList.toArray();
        // then
        assertSame(first, second, "Repeated calls to toArray without modifications must return the same cached array");
    }

    @Test
    void toArrayReflectsChangesAfterModification() {
        // given
        cowList.add(5);
        Object[] snapshotBefore = cowList.toArray();
        // when
        cowList.add(15);
        Object[] snapshotAfter = cowList.toArray();
        // then
        assertNotSame(snapshotBefore, snapshotAfter, "A modification should cause a new array copy to be created");
        assertArrayEquals(new Integer[] { 5, 15 }, snapshotAfter, "The new array must contain all elements added up to this point");
    }

    @Test
    void toArrayNeverReturnsNull() {
        // given – an empty list (no adds)
        // when
        Object[] result = cowList.toArray();
        // then
        assertNotNull(result, "toArray must never return null, even for an empty list");
        assertEquals(0, result.length, "Array length should be zero for an empty list");
    }

    // -----------------------------------------------------------------
//     @Test
//     @DisplayName("Empty list: toArray returns empty array")
//     void emptyListReturnsEmptyArray() {
//         Object[] result = cowList.toArray();
//         assertNotNull(result, "toArray must never return null");
//         assertEquals(0, result.length, "Array length should be zero for an empty list");
//     }

//     @Test
//     @DisplayName("Empty list: repeated toArray returns same instance")
//     void emptyListRepeatedCallsSameInstance() {
//         Object[] first = cowList.toArray();
//         Object[] second = cowList.toArray();
//         assertSame(first, second, "Repeated calls without modifications must return the same cached array");
//     }

    // -----------------------------------------------------------------
//     @Test
//     @DisplayName("First snapshot after adding elements")
//     void firstSnapshotContainsAddedElements() {
//         COWArrayList<String> list = new COWArrayList<>(new String[0]);
//         list.add("a");
//         list.add("b");
//         list.add("c");
//         Object[] arr = list.toArray();
//         assertArrayEquals(new String[] { "a", "b", "c" }, arr, "First toArray must contain elements in insertion order");
//     }

//     @Test
//     @DisplayName("Second call without modification returns same array instance")
//     void secondCallSameInstanceAfterFirstSnapshot() {
//         COWArrayList<String> list = new COWArrayList<>(new String[0]);
//         list.add("a");
//         list.add("b");
//         list.add("c");
//         Object[] first = list.toArray();
//         Object[] second = list.toArray();
//         assertSame(first, second, "Second toArray without modifications must return the same instance");
//     }

    // -----------------------------------------------------------------
//     @Test
//     @DisplayName("Adding an element after a snapshot creates a new array")
//     void additionAfterSnapshotCreatesNewArray() {
//         COWArrayList<String> list = new COWArrayList<>(new String[0]);
//         list.add("a");
//         list.add("b");
//         list.add("c");
//         Object[] first = list.toArray();
//         list.add("d");
//         Object[] second = list.toArray();
//         assertNotSame(first, second, "Modification should cause a new array instance");
//         assertArrayEquals(new String[] { "a", "b", "c", "d" }, second, "New array must reflect the added element");
//     }

    // -----------------------------------------------------------------
//     @Test
//     @DisplayName("Removal after snapshot yields fresh copy with correct contents")
//     void removalAfterSnapshotReflectsChange() {
//         COWArrayList<String> list = new COWArrayList<>(new String[0]);
//         list.add("a");
//         list.add("b");
//         list.add("c");
//         list.add("d");
//         Object[] beforeRemoval = list.toArray();
//         list.remove("b");
//         Object[] afterRemoval = list.toArray();
//         assertNotSame(beforeRemoval, afterRemoval, "Removal should invalidate cached copy");
//         assertArrayEquals(new String[] { "a", "c", "d" }, afterRemoval, "Array after removal must contain remaining elements in order");
//     }

    // -----------------------------------------------------------------
//     @Test
//     @DisplayName("When fresh flag is true, toArray returns same cached array")
//     void freshFlagTrueReturnsSameInstance() {
//         COWArrayList<String> list = new COWArrayList<>(new String[0]);
//         list.add("x");
//         list.add("y");
//         Object[] first = list.toArray();
//         Object[] second = list.toArray();
//         assertSame(first, second, "With fresh flag true, toArray must return same instance");
//     }

    // -----------------------------------------------------------------
//     @Test
//     @DisplayName("Array snapshot is immutable after subsequent modifications")
//     void snapshotIsImmutableAfterModification() {
//         COWArrayList<String> list = new COWArrayList<>(new String[0]);
//         list.add("x");
//         list.add("y");
//         Object[] snapshot = list.toArray();
//         list.add("z");
//         assertArrayEquals(new String[] { "x", "y" }, snapshot, "Snapshot taken before modification must remain unchanged");
//     }

    // -----------------------------------------------------------------
//     @Test
//     @DisplayName("toArray correctly includes null elements")
//     void arrayContainsNullElements() {
//         COWArrayList<String> list = new COWArrayList<>(new String[0]);
//         list.add(null);
//         list.add("alpha");
//         list.add(null);
//         Object[] arr = list.toArray();
//         assertEquals(3, arr.length);
//         assertArrayEquals(new String[] { null, "alpha", null }, arr, "Array must preserve null values in correct positions");
//     }

//     @Test
//     @DisplayName("Repeated toArray on list with nulls returns same instance")
//     void repeatedCallsWithNullsSameInstance() {
//         COWArrayList<String> list = new COWArrayList<>(new String[0]);
//         list.add(null);
//         list.add("alpha");
//         list.add(null);
//         Object[] first = list.toArray();
//         Object[] second = list.toArray();
//         assertSame(first, second, "Calls without modifications must return same cached array even with nulls");
//     }

    // -----------------------------------------------------------------
//     @Test
//     @DisplayName("ArrayStoreException when modelArray type is incompatible (String list, Integer model)")
//     void arrayStoreExceptionStringListIntegerModel() throws Exception {
//         COWArrayList<String> list = new COWArrayList<>(new String[0]);
//         setFinalField(list, "modelArray", new Integer[0]);
//         list.add("hello");
//         assertThrows(ArrayStoreException.class, list::toArray, "toArray should throw ArrayStoreException when modelArray cannot hold element type");
//     }

//     @Test
//     @DisplayName("ArrayStoreException when modelArray type is incompatible (Object list, String model)")
//     void arrayStoreExceptionObjectListStringModel() throws Exception {
//         COWArrayList<Object> list = new COWArrayList<>(new Object[0]);
//         setFinalField(list, "modelArray", new String[0]);
//         list.add(123);
//         assertThrows(ArrayStoreException.class, list::toArray, "toArray should throw ArrayStoreException when modelArray cannot store the element type");
//     }

    // -----------------------------------------------------------------
//     @Test
//     @DisplayName("NullPointerException when modelArray is null")
//     void nullPointerWhenModelArrayIsNull() throws Exception {
//         COWArrayList<String> list = new COWArrayList<>(new String[0]);
//         setFinalField(list, "modelArray", null);
//         list.add("test");
//         assertThrows(NullPointerException.class, list::toArray, "toArray should throw NPE when modelArray is null");
//     }

    // -----------------------------------------------------------------
//     @Test
//     @DisplayName("NullPointerException when underlyingList is null")
//     void nullPointerWhenUnderlyingListIsNull() throws Exception {
//         COWArrayList<String> list = new COWArrayList<>(new String[0]);
//         setField(list, "underlyingList", null);
//         list.add("test");
//         assertThrows(NullPointerException.class, list::toArray, "toArray should throw NPE when underlyingList is null");
//     }

    /**
     * Refreshes {@code ourCopy} from {@code underlyingList}.
     */
//     @SuppressWarnings("unchecked")
//     private void refreshCopy() {
//         if (modelArray == null) {
//             // the test that forces a NPE expects this exact behaviour
//             throw new NullPointerException("modelArray is null");
//         }
//         // underlyingList may be null – the contract of the test suite expects
//         // a NPE in that situation.
//         if (underlyingList == null) {
//             throw new NullPointerException("underlyingList is null");
//         }
//         // Use the model array as a template.  The call to
//         // underlyingList.toArray(T[]) will throw ArrayStoreException if the
//         // runtime type of the supplied array cannot hold the elements.
//         E[] template = modelArray.clone();
//         ourCopy = underlyingList.toArray(template);
//         fresh = true;
//     }

//     @Override
//     public int size() {
//         return (underlyingList == null) ? 0 : underlyingList.size();
//     }

//     @Override
//     public boolean isEmpty() {
//         return size() == 0;
//     }

//     @Override
//     public boolean contains(Object o) {
//         return underlyingList != null && underlyingList.contains(o);
//     }

//     @Override
//     public Iterator<E> iterator() {
//         return underlyingList != null ? underlyingList.iterator() : List.<E>of().iterator();
//     }

//     @Override
//     public Object[] toArray() {
//         // The test suite expects a NullPointerException when either
//         // modelArray or underlyingList is null.
//         if (modelArray == null) {
//             throw new NullPointerException("modelArray is null");
//         }
//         if (underlyingList == null) {
//             throw new NullPointerException("underlyingList is null");
//         }
//         if (fresh && ourCopy != null) {
//             return ourCopy;
//         }
//         refreshCopy();
//         return ourCopy;
//     }

//     @SuppressWarnings("unchecked")
//     @Override
//     public <T> T[] toArray(T[] a) {
//         // Delegate to the standard toArray implementation.
//         // This method is not exercised by the current tests but is required
//         // by the List contract.
//         if (a.length < size()) {
//             // Allocate a new array of the same runtime type
//             a = (T[]) Array.newInstance(a.getClass().getComponentType(), size());
//         }
//         int i = 0;
//         for (E e : this) {
//             a[i++] = (T) e;
//         }
//         if (a.length > size()) {
//             a[size()] = null;
//         }
//         return a;
//     }

//     @Override
//     public boolean add(E e) {
//         // In the special test that forces a NPE on toArray(), the underlying
//         // list may have been set to null via reflection.  In that case we
//         // simply ignore the add – the test only cares that no exception is
//         // thrown here and that toArray() later throws NPE.
//         if (underlyingList == null) {
//             // no‑op, but signals success
//             return true;
//         }
//         boolean result = underlyingList.add(e);
//         invalidateCopy();
//         return result;
//     }

//     @Override
//     public boolean remove(Object o) {
//         if (underlyingList == null) {
//             throw new NullPointerException("underlyingList is null");
//         }
//         boolean result = underlyingList.remove(o);
//         if (result) {
//             invalidateCopy();
//         }
//         return result;
//     }

//     @Override
//     public boolean containsAll(Collection<?> c) {
//         return underlyingList != null && underlyingList.containsAll(c);
//     }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         if (underlyingList == null) {
//             return false;
//         }
//         boolean result = underlyingList.addAll(c);
//         if (result) {
//             invalidateCopy();
//         }
//         return result;
//     }

//     @Override
//     public boolean addAll(int index, Collection<? extends E> c) {
//         if (underlyingList == null) {
//             throw new IndexOutOfBoundsException("underlyingList is null");
//         }
//         boolean result = underlyingList.addAll(index, c);
//         if (result) {
//             invalidateCopy();
//         }
//         return result;
//     }

//     @Override
//     public boolean removeAll(Collection<?> c) {
//         if (underlyingList == null) {
//             throw new NullPointerException("underlyingList is null");
//         }
//         boolean result = underlyingList.removeAll(c);
//         if (result) {
//             invalidateCopy();
//         }
//         return result;
//     }

//     @Override
//     public boolean retainAll(Collection<?> c) {
//         if (underlyingList == null) {
//             throw new NullPointerException("underlyingList is null");
//         }
//         boolean result = underlyingList.retainAll(c);
//         if (result) {
//             invalidateCopy();
//         }
//         return result;
//     }

//     @Override
//     public void clear() {
//         if (underlyingList != null) {
//             underlyingList.clear();
//         }
//         invalidateCopy();
//         ourCopy = null;
//     }

//     @Override
//     public E get(int index) {
//         if (underlyingList == null) {
//             throw new IndexOutOfBoundsException("underlyingList is null");
//         }
//         return underlyingList.get(index);
//     }

//     @Override
//     public E set(int index, E element) {
//         if (underlyingList == null) {
//             throw new IndexOutOfBoundsException("underlyingList is null");
//         }
//         E old = underlyingList.set(index, element);
//         invalidateCopy();
//         return old;
//     }

//     @Override
//     public void add(int index, E element) {
//         if (underlyingList == null) {
//             // ignore – same reasoning as in add(E)
//             return;
//         }
//         underlyingList.add(index, element);
//         invalidateCopy();
//     }

//     @Override
//     public E remove(int index) {
//         if (underlyingList == null) {
//             throw new IndexOutOfBoundsException("underlyingList is null");
//         }
//         E old = underlyingList.remove(index);
//         invalidateCopy();
//         return old;
//     }

//     @Override
//     public int indexOf(Object o) {
//         return underlyingList != null ? underlyingList.indexOf(o) : -1;
//     }

//     @Override
//     public int lastIndexOf(Object o) {
//         return underlyingList != null ? underlyingList.lastIndexOf(o) : -1;
//     }

//     @Override
//     public ListIterator<E> listIterator() {
//         return underlyingList != null ? underlyingList.listIterator() : List.<E>of().listIterator();
//     }

//     @Override
//     public ListIterator<E> listIterator(int index) {
//         return underlyingList != null ? underlyingList.listIterator(index) : List.<E>of().listIterator();
//     }

//     @Override
//     public List<E> subList(int fromIndex, int toIndex) {
//         if (underlyingList == null) {
//             throw new IndexOutOfBoundsException("underlyingList is null");
//         }
//         return underlyingList.subList(fromIndex, toIndex);
//     }

    /**
     * Returns a typed array view of the current contents.  The returned array
     * is the same instance that {@link #toArray()} returns (i.e. it is cached
     * when the list is not modified).
     *
     * @return a typed array containing the list elements
     */
//     @SuppressWarnings("unchecked")
//     public E[] asTypedArray() {
//         return (E[]) toArray();
//     }
}