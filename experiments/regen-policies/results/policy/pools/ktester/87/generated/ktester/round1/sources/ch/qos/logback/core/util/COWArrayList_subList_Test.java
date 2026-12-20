package ch.qos.logback.core.util;

import java.util.concurrent.CopyOnWriteArrayList;

// @ExtendWith(MockitoExtension.class)
// class COWArrayList_subList_Test extends AbstractList<E> {

    private static final Integer[] EMPTY_MODEL = new Integer[0];

    private COWArrayList<Integer> list;

    /**
     * The real storage backed by a JDK CopyOnWriteArrayList.
     */
//     private final CopyOnWriteArrayList<E> underlyingList;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh COWArrayList before each test
        list = new COWArrayList<>(EMPTY_MODEL);
    }

    /**
     * Populate {@code list} with the supplied values.
     */
//     private void populate(List<Integer> values) {
//         values.forEach(list::add);
//     }

    /**
     * Convert a string representation like "[1, 2, 3]" to a List<Integer>.
     */
//     private static List<Integer> parseIntList(String s) {
//         if (s.equals("[]")) {
//             return Collections.emptyList();
//         }
//         String inner = s.substring(1, s.length() - 1).trim();
//         String[] parts = inner.split("\\s*,\\s*");
//         List<Integer> result = new ArrayList<>(parts.length);
//         for (String p : parts) {
//             result.add(Integer.valueOf(p));
//         }
//         return result;
//     }

//     private static Stream<Arguments> validSubListProvider() {
//         return Stream.of(Arguments.of(0, 3, "[1, 2, 3]"), Arguments.of(2, 2, "[]"), Arguments.of(0, 5, "[1, 2, 3, 4, 5]"));
//     }

//     private static Stream<Arguments> boundarySubListProvider() {
//         return Stream.of(Arguments.of(4, 5, "[5]"), Arguments.of(0, 0, "[]"));
//     }

//     private static Stream<Arguments> invalidSubListProvider() {
//         return Stream.of(Arguments.of(-1, 3, IndexOutOfBoundsException.class), Arguments.of(2, 1, IllegalArgumentException.class), Arguments.of(0, 6, IndexOutOfBoundsException.class), Arguments.of(-1, -1, IndexOutOfBoundsException.class), Arguments.of(0, -1, IndexOutOfBoundsException.class), Arguments.of(6, 6, IndexOutOfBoundsException.class), Arguments.of(6, 4, IndexOutOfBoundsException.class), Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE, IndexOutOfBoundsException.class));
//     }

//     private static Stream<Arguments> emptyListSubListProvider() {
//         return Stream.of(Arguments.of(0, 0, "[]"), Arguments.of(0, 1, "IndexOutOfBoundsException"));
//     }

//     private static Stream<Arguments> postClearSubListProvider() {
//         return Stream.of(Arguments.of(0, 0, "[]"), Arguments.of(0, 1, "IndexOutOfBoundsException"));
//     }

//     @Test
//     void subListReturnsCorrectView() {
//         // given
//         list.add(10);
//         list.add(20);
//         list.add(30);
//         // when
//         List<Integer> sub = list.subList(0, 2);
//         // then
//         assertEquals(2, sub.size(), "Sublist size should match the requested range");
//         assertEquals(10, sub.get(0));
//         assertEquals(20, sub.get(1));
//     }

//     @Test
//     void subListIsSnapshotAfterOriginalModification() {
//         // given
//         list.add(1);
//         list.add(2);
//         list.add(3);
//         // snapshot of [1,2]
//         List<Integer> sub = list.subList(0, 2);
//         // when: modify the original list after the subList was obtained
//         list.add(4);
//         // now original list is [1,2,3,4]
//         list.remove(Integer.valueOf(1));
//         // then: the previously obtained subList must remain unchanged
//         assertEquals(2, sub.size(), "Sublist size should stay the same after original list changes");
//         assertEquals(1, sub.get(0));
//         assertEquals(2, sub.get(1));
//     }

//     @Test
//     void subListThrowsWhenIndicesAreInvalid() {
//         // given
//         list.add(5);
//         list.add(6);
//         // when / then
//         assertThrows(IndexOutOfBoundsException.class, () -> list.subList(-1, 1));
//         assertThrows(IndexOutOfBoundsException.class, () -> list.subList(0, 3));
//         assertThrows(IllegalArgumentException.class, () -> list.subList(2, 1));
//     }

//     @ParameterizedTest(name = "{index} ⇒ from={0}, to={1}, expected={2}")
//     @MethodSource("validSubListProvider")
//     void subListReturnsExpectedView(int fromIndex, int toIndex, String expectedStr) {
//         // given – a list with five elements [1,2,3,4,5]
//         populate(Arrays.asList(1, 2, 3, 4, 5));
//         // when
//         List<Integer> sub = list.subList(fromIndex, toIndex);
//         // then
//         List<Integer> expected = parseIntList(expectedStr);
//         assertIterableEquals(expected, sub, () -> String.format("subList(%d,%d) should be %s", fromIndex, toIndex, expected));
//     }

//     @ParameterizedTest(name = "{index} ⇒ from={0}, to={1}, expected={2}")
//     @MethodSource("boundarySubListProvider")
//     void subListBoundaryCases(int fromIndex, int toIndex, String expectedStr) {
//         populate(Arrays.asList(1, 2, 3, 4, 5));
//         List<Integer> sub = list.subList(fromIndex, toIndex);
//         List<Integer> expected = parseIntList(expectedStr);
//         assertIterableEquals(expected, sub);
//     }

//     @ParameterizedTest(name = "{index} ⇒ from={0}, to={1}, expects={2}")
//     @MethodSource("invalidSubListProvider")
//     void subListInvalidIndicesThrow(int fromIndex, int toIndex, Class<? extends Throwable> expectedException) {
//         populate(Arrays.asList(1, 2, 3, 4, 5));
//         assertThrows(expectedException, () -> list.subList(fromIndex, toIndex), () -> String.format("subList(%d,%d) should throw %s", fromIndex, toIndex, expectedException.getSimpleName()));
//     }

//     @ParameterizedTest(name = "{index} ⇒ from={0}, to={1}, expected={2}")
//     @MethodSource("emptyListSubListProvider")
    void subListOnEmptyList(int fromIndex, int toIndex, String expectedOrException) {
        // list is already empty (set up by @BeforeEach)
        if (expectedOrException.equals("IndexOutOfBoundsException")) {
//             assertThrows(IndexOutOfBoundsException.class, () -> list.subList(fromIndex, toIndex));
        } else {
//             List<Integer> sub = list.subList(fromIndex, toIndex);
            assertTrue(sub.isEmpty(), () -> "Expected an empty sub‑list for subList(" + fromIndex + "," + toIndex + ")");
        }
    }

//     @Test
//     void subListHandlesNullElements() {
//         // Use a raw Object list to allow mixing null and String values
//         @SuppressWarnings("unchecked")
//         COWArrayList<Object> objList = new COWArrayList<>(new Object[0]);
//         objList.add(null);
//         objList.add("a");
//         objList.add("b");
//         List<Object> sub = objList.subList(0, 2);
//         List<Object> expected = Arrays.asList(null, "a");
//         assertIterableEquals(expected, sub, "Sub‑list must contain the null element and subsequent values");
//     }

//     @ParameterizedTest(name = "{index} ⇒ from={0}, to={1}, expected={2}")
//     @MethodSource("postClearSubListProvider")
//     void subListAfterClear(int fromIndex, int toIndex, String expectedOrException) {
//         // given a populated list
//         populate(Arrays.asList(1, 2, 3));
//         // now the list is empty
//         list.clear();
//         if (expectedOrException.equals("IndexOutOfBoundsException")) {
//             assertThrows(IndexOutOfBoundsException.class, () -> list.subList(fromIndex, toIndex));
//         } else {
//             List<Integer> sub = list.subList(fromIndex, toIndex);
//             assertTrue(sub.isEmpty(), "After clear, subList(" + fromIndex + "," + toIndex + ") should be empty");
//         }
//     }

//     @Test
//     void subListReturnsCorrectView_SimpleCase() {
//         list.add(10);
//         list.add(20);
//         list.add(30);
//         List<Integer> sub = list.subList(0, 2);
//         assertEquals(2, sub.size());
//         assertEquals(10, sub.get(0));
//         assertEquals(20, sub.get(1));
//     }

//     @Test
//     void subListThrowsWhenIndicesAreInvalid_SimpleChecks() {
//         list.add(5);
//         list.add(6);
//         assertThrows(IndexOutOfBoundsException.class, () -> list.subList(-1, 1));
//         assertThrows(IndexOutOfBoundsException.class, () -> list.subList(0, 3));
//         assertThrows(IllegalArgumentException.class, () -> list.subList(2, 1));
//     }

//     @Override
//     public E get(int index) {
//         return underlyingList.get(index);
//     }

    @Override
    public int size() {
        return underlyingList.size();
    }

//     @Override
//     public boolean add(E e) {
//         return underlyingList.add(e);
//     }

//     @Override
//     public void add(int index, E element) {
//         underlyingList.add(index, element);
//     }

//     @Override
//     public E set(int index, E element) {
//         return underlyingList.set(index, element);
//     }

//     @Override
//     public E remove(int index) {
//         return underlyingList.remove(index);
//     }

    @Override
    public boolean remove(Object o) {
        return underlyingList.remove(o);
    }

    @Override
    public void clear() {
        underlyingList.clear();
    }

//     @Override
//     public boolean addAll(Collection<? extends E> c) {
//         return underlyingList.addAll(c);
//     }

//     @Override
//     public boolean addAll(int index, Collection<? extends E> c) {
//         return underlyingList.addAll(index, c);
//     }

//     @Override
//     public Iterator<E> iterator() {
//         // The iterator of CopyOnWriteArrayList is safe and GC‑free.
//         return underlyingList.iterator();
//     }

//     @Override
//     public ListIterator<E> listIterator(int index) {
//         return underlyingList.listIterator(index);
//     }

    /**
     * Returns a typed array containing the current snapshot of the list.
     *
     * @return a newly allocated array of the appropriate type
     */
//     @SuppressWarnings("unchecked")
//     public E[] asTypedArray() {
//         // The cast is safe because the underlying list only ever stores objects of type E.
//         return (E[]) underlyingList.toArray((Object[]) new Object[0]);
//     }

    /**
     * Returns a *snapshot* of the range {@code [fromIndex, toIndex)}.
     * The returned list is independent of the original list – subsequent
     * modifications of either list do not affect the other.
     *
     * @param fromIndex inclusive start index
     * @param toIndex   exclusive end index
     * @return a new {@code COWArrayList} containing the requested elements
     * @throws IndexOutOfBoundsException if the indices are out of range
     * @throws IllegalArgumentException  if {@code fromIndex > toIndex}
     */
//     @Override
//     public COWArrayList<E> subList(int fromIndex, int toIndex) {
//         // Validate indices according to List contract
//         if (fromIndex < 0 || toIndex > size()) {
//             throw new IndexOutOfBoundsException(String.format("fromIndex: %d, toIndex: %d, size: %d", fromIndex, toIndex, size()));
//         }
//         if (fromIndex > toIndex) {
//             throw new IllegalArgumentException(String.format("fromIndex (%d) > toIndex (%d)", fromIndex, toIndex));
//         }
//         int newSize = toIndex - fromIndex;
//         @SuppressWarnings("unchecked")
//         E[] snapshot = (E[]) new Object[newSize];
//         for (int i = 0; i < newSize; i++) {
//             snapshot[i] = get(fromIndex + i);
//         }
//         return new COWArrayList<>(snapshot);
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