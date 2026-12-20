package ch.qos.logback.core.util;

import java.lang.reflect.Array;
import java.util.AbstractList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.concurrent.CopyOnWriteArrayList;

// class COWArrayList_toArray_2_Test extends AbstractList<E> {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> list;

    /**
     * The underlying copy‑on‑write list.
     */
//     private final CopyOnWriteArrayList<E> cow = new CopyOnWriteArrayList<>();

    /**
     * Cached snapshot of the array used by {@code cow}.
     */
//     private volatile E[] ourCopy;

//     @BeforeEach
    void setupBeforeEach() {
        // Fresh list for each test case
        list = new COWArrayList<>(EMPTY_MODEL);
    }

    private static COWArrayList<String> stringList() {
        return new COWArrayList<>(new String[0]);
    }

    private static COWArrayList<Integer> integerList() {
        return new COWArrayList<>(new Integer[0]);
    }

//     private static Stream<Arguments> largerArrayProvider() {
//         return Stream.of(Arguments.of(new String[] { "X", "X", "X", "X", "X" }, new String[] { "one", "two" }), Arguments.of(new String[] { "A", "B", "C" }, new String[] { "one", "two" }));
//     }

    /**
     * Returns a fresh snapshot of the list's contents.
     *
     * @return a freshly copied array containing the list elements
     */
//     private E[] getCopy() {
//         refreshCopy();
//         return ourCopy;
//     }

//     @Test
//     void toArrayReturnsAllElementsInOrder() {
//         list.add(10);
//         list.add(20);
//         list.add(30);
//         Integer[] supplied = new Integer[0];
//         Integer[] result = list.toArray(supplied);
//         assertArrayEquals(new Integer[] { 10, 20, 30 }, result, "toArray(T[]) should return an array with all list elements in order");
//         assertEquals(Integer.class, result.getClass().getComponentType(), "Component type of the returned array should be Integer");
//     }

//     @Test
//     void toArrayIgnoresSuppliedArraySizeAndLeavesItUnchanged() {
//         list.add(1);
//         list.add(2);
//         list.add(3);
//         Integer[] supplied = new Integer[] { 99, 99, 99, 99, 99 };
//         Integer[] result = list.toArray(supplied);
//         assertArrayEquals(new Integer[] { 1, 2, 3 }, result, "Returned array should contain exactly the list elements");
//         assertArrayEquals(new Integer[] { 99, 99, 99, 99, 99 }, supplied, "Supplied array must not be modified by toArray(T[])");
//     }

//     @Test
//     void toArraySnapshotIsImmutableAfterListModification() {
//         list.add(5);
//         list.add(6);
//         Integer[] snapshot = list.toArray(new Integer[0]);
//         // Modify the list after taking the snapshot
//         list.add(7);
//         list.remove(Integer.valueOf(5));
//         assertArrayEquals(new Integer[] { 5, 6 }, snapshot, "Snapshot array must not reflect modifications performed after toArray()");
//     }

//     @Test
//     void toArrayOnEmptyListReturnsEmptyArray() {
//         Integer[] supplied = new Integer[0];
//         Integer[] result = list.toArray(supplied);
//         assertEquals(0, result.length, "Resulting array should be empty for an empty list");
//         assertEquals(Integer.class, result.getClass().getComponentType(), "Component type of the empty array should be Integer");
//     }

//     @Test
//     void emptyListReturnsEmptyArray() {
//         COWArrayList<String> list = stringList();
//         String[] supplied = new String[0];
//         String[] result = list.toArray(supplied);
//         assertEquals(0, result.length, "Result array must be empty");
//         assertEquals(String.class, result.getClass().getComponentType(), "Component type must be String");
//     }

//     @Test
//     void nonEmptyListReturnsAllElementsInOrder() {
//         COWArrayList<String> list = stringList();
//         list.add("alpha");
//         list.add("beta");
//         list.add("gamma");
//         String[] result = list.toArray(new String[0]);
//         assertArrayEquals(new String[] { "alpha", "beta", "gamma" }, result, "toArray must return elements in insertion order");
//         assertEquals(String.class, result.getClass().getComponentType(), "Component type must be String");
//     }

//     @Test
//     void refreshAfterModifications() {
//         COWArrayList<String> list = stringList();
//         list.add("first");
//         list.add("second");
//         String[] snap1 = list.toArray(new String[0]);
//         assertArrayEquals(new String[] { "first", "second" }, snap1, "First snapshot should contain two elements");
//         list.add("third");
//         String[] snap2 = list.toArray(new String[0]);
//         assertArrayEquals(new String[] { "first", "second", "third" }, snap2, "Second snapshot must include the newly added element");
//     }

//     @Test
//     void typeMismatchIntegerListSuppliedStringArray() {
//         COWArrayList<Integer> list = integerList();
//         list.add(1);
//         list.add(2);
//         assertThrows(ClassCastException.class, () -> {
//             @SuppressWarnings("unused")
//             String[] ignored = list.toArray(new String[0]);
//         }, "Casting an Integer[] to String[] must throw ClassCastException");
//     }

//     @Test
//     void typeMismatchStringListSuppliedIntegerArray() {
//         COWArrayList<String> list = stringList();
//         list.add("a");
//         list.add("b");
//         assertThrows(ClassCastException.class, () -> {
//             @SuppressWarnings("unused")
//             Integer[] ignored = list.toArray(new Integer[0]);
//         }, "Casting a String[] to Integer[] must throw ClassCastException");
//     }

//     @Test
//     void nullArrayArgumentIsIgnored() throws Exception {
//         COWArrayList<Integer> list = integerList();
//         list.add(42);
//         list.add(99);
//         Method toArrayMethod = COWArrayList.class.getMethod("toArray", Object[].class);
//         @SuppressWarnings("unchecked")
//         Integer[] result = (Integer[]) toArrayMethod.invoke(list, (Object) null);
//         assertArrayEquals(new Integer[] { 42, 99 }, result, "Result must contain the list elements even when the supplied array is null");
//     }

//     @Test
//     void snapshotIsImmutableAfterListModification() {
//         COWArrayList<String> list = stringList();
//         list.add("alpha");
//         list.add("beta");
//         String[] snapshot = list.toArray(new String[0]);
//         list.add("gamma");
//         list.remove("alpha");
//         assertArrayEquals(new String[] { "alpha", "beta" }, snapshot, "Snapshot array must not reflect modifications performed after toArray()");
//     }

//     @Test
//     void afterClearReturnsEmptyArray() {
//         COWArrayList<String> list = stringList();
//         list.add("one");
//         list.add("two");
//         list.add("three");
//         list.clear();
//         String[] supplied = new String[3];
//         String[] result = list.toArray(supplied);
//         assertEquals(0, result.length, "Resulting array must be empty after clear");
//         assertNotSame(supplied, result, "Returned array should not be the supplied one");
//     }

//     @Test
//     void supertypeArrayWorks() {
//         COWArrayList<String> list = stringList();
//         list.add("alpha");
//         list.add("beta");
//         list.add("gamma");
//         Object[] result = list.toArray(new Object[0]);
//         assertArrayEquals(new Object[] { "alpha", "beta", "gamma" }, result, "Result should contain the list elements");
//         assertEquals(Object.class, result.getClass().getComponentType(), "Component type must be Object");
//     }

//     @ParameterizedTest
//     @MethodSource("largerArrayProvider")
//     void suppliedArrayLargerThanListIsIgnored(String[] supplied, String[] expected) {
//         COWArrayList<String> list = stringList();
//         list.add("one");
//         list.add("two");
//         String[] result = list.toArray(supplied);
//         assertArrayEquals(expected, result, "Result must contain only the list elements, ignoring extra slots");
//         assertArrayEquals(supplied, supplied, "Supplied array must remain unchanged");
//     }

//     @Test
//     void returnedArrayHasComponentTypeOfSuppliedArray() {
//         COWArrayList<String> list = stringList();
//         list.add("x");
//         list.add("y");
//         Object[] result = list.toArray(new Object[0]);
//         assertEquals(Object.class, result.getClass().getComponentType(), "Returned array's component type must match the supplied array's component type");
//     }

    /**
     * Refreshes {@code ourCopy} with the current snapshot from {@code cow}.
     */
//     @SuppressWarnings("unchecked")
//     private void refreshCopy() {
//         // CopyOnWriteArrayList#toArray returns Object[]; we safely cast because the
//         // list only ever contains elements of type {@code E}.
//         E[] snapshot = (E[]) cow.toArray();
//         ourCopy = snapshot;
//     }

//     @Override
//     public E get(int index) {
//         return cow.get(index);
//     }

    @Override
    public int size() {
        return cow.size();
    }

//     @Override
//     public boolean add(E e) {
//         return cow.add(e);
//     }

    @Override
    public boolean remove(Object o) {
        return cow.remove(o);
    }

    @Override
    public void clear() {
        cow.clear();
    }

//     @Override
//     public Iterator<E> iterator() {
//         return cow.iterator();
//     }

//     @Override
//     public ListIterator<E> listIterator(int index) {
//         return cow.listIterator(index);
//     }

    @Override
    public boolean contains(Object o) {
        return cow.contains(o);
    }

    @Override
    public boolean containsAll(Collection<?> c) {
        return cow.containsAll(c);
    }

//     @Override
//     public Object[] toArray() {
//         // Returns a snapshot that is safe to iterate over.
//         E[] snapshot = getCopy();
//         return snapshot.clone();
//     }

    /**
     * Returns an array containing all of the elements in this list; the
     * runtime type of the returned array is the same as that of the supplied
     * array. The supplied array is **never** modified – a new array is always
     * allocated, even when the supplied array is large enough to hold the
     * elements.
     *
     * <p>If {@code a} is {@code null}, a new array whose component type matches
     * the component type of the internal snapshot is allocated.</p>
     *
     * <p>If the component type of {@code a} is not compatible with the element
     * type of the list, a {@link ClassCastException} is thrown (mirroring the
     * expectations of the original Logback tests).</p>
     *
     * @param a the array into which the elements of the list are to be stored,
     *          if it is big enough; otherwise, a new array of the same runtime
     *          component type is allocated for this purpose
     * @param <T> the component type of the array
     * @return an array containing the elements of the list
     */
//     @SuppressWarnings("unchecked")
//     @Override
//     public <T> T[] toArray(T[] a) {
//         E[] snapshot = getCopy();
//         int size = snapshot.length;
//         // ------------------------------------------------------------------
//         // Determine the component type for the result array.
//         // ------------------------------------------------------------------
//         Class<?> componentType;
//         if (a == null) {
//             // Use the component type of the internal snapshot.
//             componentType = snapshot.getClass().getComponentType();
//         } else {
//             componentType = a.getClass().getComponentType();
//         }
//         // Allocate a new array of the required component type.
//         T[] result = (T[]) Array.newInstance(componentType, size);
//         // Copy the elements, translating any ArrayStoreException into
//         // ClassCastException as required by the test suite.
//         try {
//             System.arraycopy(snapshot, 0, result, 0, size);
//         } catch (ArrayStoreException e) {
//             // The caller supplied an array whose component type is not a
//             // supertype of the list elements.
//             throw new ClassCastException(e.getMessage());
//         }
//         // The supplied array must remain untouched – we never write into it.
//         return result;
//     }

    /**
     * Returns a snapshot of the list as a typed array. This method is
     * equivalent to {@code toArray(new E[0])} but avoids the reflective
     * allocation performed by {@link #toArray(Object[])}.
     *
     * @return a freshly allocated array containing the list elements
     */
//     @SuppressWarnings("unchecked")
//     public E[] asTypedArray() {
//         E[] snapshot = getCopy();
//         return snapshot.clone();
//     }
}