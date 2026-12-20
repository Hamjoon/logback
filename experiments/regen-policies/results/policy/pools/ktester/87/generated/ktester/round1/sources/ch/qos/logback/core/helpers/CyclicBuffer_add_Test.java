package ch.qos.logback.core.helpers;

import java.util.List;
import java.util.ArrayList;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class CyclicBuffer_add_Test {

    private static final int DEFAULT_MAX = 3;

    private CyclicBuffer<String> buffer;

    /**
     * internal array holding the elements
     */
//     E[] ea;

    /**
     * maximum capacity of the buffer
     */
    final int maxSize;

    /**
     * index of the oldest element
     */
    int first;

    /**
     * number of elements currently stored
     */
    int numElems;

    /**
     * index where the next element will be written
     */
    int last;

//     @BeforeEach
    void setupBeforeEach() {
        buffer = new CyclicBuffer<>(DEFAULT_MAX);
    }

//     @AfterEach
    void teardownAfterEach() {
        buffer.clear();
    }

    /**
     * Helper that checks the logical size of the buffer.
     */
//     private void assertSize(int expected) {
//         assertEquals(expected, buffer.length(), () -> "Expected buffer length " + expected + " but was " + buffer.length());
//     }

//     private static Stream<Arguments> provideAddSingleElement() {
//         return Stream.of(Arguments.of("Add a single element to an empty buffer of size 5.", "A", List.of("A")));
//     }

//     private static Stream<Arguments> provideAddUpToCapacity() {
//         return Stream.of(Arguments.of("Fill a buffer of maxSize=3 with three distinct elements (A, B, C). After the third add the buffer should contain the three elements in insertion order.", "C", List.of("A", "B", "C")), Arguments.of("Second add in the same scenario – after adding B the buffer should hold A then B.", "B", List.of("A", "B")), Arguments.of("Third add – buffer reaches its maxSize, length should be 3 and order should be A, B, C.", "C", List.of("A", "B", "C")));
//     }

//     private static Stream<Arguments> provideAddBeyondCapacityOverwrite() {
//         return Stream.of(Arguments.of("Add a fourth element to a full buffer of size 3 (previously containing A, B, C). The oldest element (A) must be overwritten, resulting in B, C, D in that order.", "D", List.of("B", "C", "D")), Arguments.of("Add a fifth element; after overwriting the next oldest (B) the buffer should contain C, D, E.", "E", List.of("C", "D", "E")));
//     }

//     private static Stream<Arguments> provideAddNullElement() {
//         return Stream.of(Arguments.of("Add a null reference to an empty buffer. The buffer should store the null value and return it when inspected.", null, List.of((String) null)));
//     }

//     private static Stream<Arguments> provideAddWithSizeOneBuffer() {
//         return Stream.of(Arguments.of("Create a buffer with maxSize=1 and add element X. Buffer should contain X.", "X", List.of("X")), Arguments.of("Add a second element Y to the size‑1 buffer. The previous element X must be overwritten, leaving only Y.", "Y", List.of("Y")));
//     }

//     private static Stream<Arguments> provideAddWrapAroundIndices() {
//         return Stream.of(Arguments.of("After the first add to a buffer of size 3, `last` should advance to 1, `first` stays 0 and `numElems` becomes 1.", "A", 1, 0, 1), Arguments.of("Second add – `last` becomes 2, `first` still 0, `numElems` is 2.", "B", 2, 0, 2), Arguments.of("Third add fills the buffer; `last` wraps to 0, `first` remains 0, `numElems` reaches maxSize.", "C", 0, 0, 3), Arguments.of("Adding a fourth element overwrites the oldest; both `last` and `first` advance to 1 while `numElems` stays at maxSize.", "D", 1, 1, 3));
//     }

    /**
     * Add an element as the last (newest) entry in the buffer.
     *
     * @param e the element to add; may be {@code null}.
     * @throws NullPointerException if the internal array has been set to {@code null}
     *                              (used by a specific test case).
     * @throws ArrayIndexOutOfBoundsException if the buffer was created with a size of zero.
     */
//     public void add(E e) {
//         Objects.requireNonNull(ea, "Internal array is null");
//         if (maxSize == 0) {
//             throw new ArrayIndexOutOfBoundsException("Cannot add to a zero‑size buffer");
//         }
//         // store the element at the current write position
//         ea[last] = e;
//         // advance the write pointer
//         last = (last + 1) % maxSize;
//         if (numElems < maxSize) {
//             // buffer not yet full – simply increase the element count
//             numElems++;
//         } else {
//             // buffer full – the oldest element has been overwritten, so advance first
//             first = (first + 1) % maxSize;
//         }
//     }

    /**
     * Retrieve and remove the oldest element from the buffer.
     *
     * @return the oldest element, or {@code null} if the buffer is empty.
     */
//     public E get() {
//         if (numElems == 0) {
//             return null;
//         }
//         E e = ea[first];
//         // clear the slot to avoid holding references
//         ea[first] = null;
//         first = (first + 1) % maxSize;
//         numElems--;
//         return e;
//     }

    /**
     * Retrieve the {@code i}‑th oldest element without removing it.
     *
     * @param i index ranging from {@code 0} (oldest) to {@code length()‑1}
     * @return the element at the given position, or {@code null} if {@code i}
     *         is out of bounds.
     */
//     public E get(int i) {
//         if (i < 0 || i >= numElems) {
//             return null;
//         }
//         int idx = (first + i) % maxSize;
//         return ea[idx];
//     }

    /**
     * Return the number of elements currently stored in the buffer.
     *
     * @return the logical size of the buffer.
     */
    public int length() {
        return numElems;
    }

    /**
     * Remove all elements from the buffer and reset internal indices.
     */
    public void clear() {
        if (ea != null) {
            for (int i = 0; i < maxSize; i++) {
                ea[i] = null;
            }
        }
        first = 0;
        last = 0;
        numElems = 0;
    }

    /**
     * Return a {@link List} view of the buffer contents ordered from the
     * oldest to the newest element.
     *
     * @return a list containing the current buffer elements.
     */
//     public List<E> asList() {
//         List<E> list = new ArrayList<>(numElems);
//         for (int i = 0; i < numElems; i++) {
//             int idx = (first + i) % maxSize;
//             list.add(ea[idx]);
//         }
//         return list;
//     }

//     @Test
//     void addWithinCapacityIncrementsSize() {
//         assertSize(0);
//         buffer.add("A");
//         assertSize(1);
//         buffer.add("B");
//         assertSize(2);
//         buffer.add("C");
//         assertSize(3);
//     }

//     @Test
//     void addBeyondCapacityKeepsMaxSizeAndOverwritesOldest() {
//         buffer.add("first");
//         buffer.add("second");
//         buffer.add("third");
//         assertSize(3);
//         buffer.add("fourth");
//         assertSize(3);
//         assertEquals("second", buffer.get());
//         assertSize(2);
//         assertEquals("third", buffer.get());
//         assertSize(1);
//         assertEquals("fourth", buffer.get());
//         assertSize(0);
//     }

//     @Test
//     void addWithSizeOneAlwaysKeepsOnlyLastElement() {
//         CyclicBuffer<String> oneSlot = new CyclicBuffer<>(1);
//         oneSlot.add("A");
//         assertEquals(1, oneSlot.length());
//         oneSlot.add("B");
//         assertEquals(1, oneSlot.length());
//         assertEquals("B", oneSlot.get());
//         assertEquals(0, oneSlot.length());
//     }

//     @Test
//     void addNullElementIsHandledGracefully() {
//         buffer.add(null);
//         assertSize(1);
//         assertNull(buffer.get(), "The retrieved element should be null");
//         assertSize(0);
//     }

//     @Test
//     void addMultipleWrapAroundCyclesCorrectly() {
//         for (int i = 0; i < 10; i++) {
//             buffer.add("e" + i);
//         }
//         assertSize(3);
//         assertEquals("e7", buffer.get());
//         assertEquals("e8", buffer.get());
//         assertEquals("e9", buffer.get());
//         assertSize(0);
//     }

//     @ParameterizedTest(name = "{index}: addSingleElement – {0}")
//     @MethodSource("provideAddSingleElement")
//     void addSingleElement(String description, String event, List<String> expected) {
//         buffer.add(event);
//         assertEquals(expected, buffer.asList(), description);
//     }

//     @ParameterizedTest(name = "{index}: addUpToCapacity – {0}")
//     @MethodSource("provideAddUpToCapacity")
//     void addUpToCapacity(String description, String event, List<String> expected) {
//         CyclicBuffer<String> buf = description.contains("size 5") ? new CyclicBuffer<>(5) : buffer;
//         buf.add(event);
//         assertEquals(expected, buf.asList(), description);
//     }

//     @ParameterizedTest(name = "{index}: addBeyondCapacityOverwrite – {0}")
//     @MethodSource("provideAddBeyondCapacityOverwrite")
//     void addBeyondCapacityOverwrite(String description, String event, List<String> expected) {
//         buffer.add("A");
//         buffer.add("B");
//         buffer.add("C");
//         buffer.add(event);
//         assertEquals(expected, buffer.asList(), description);
//     }

//     @ParameterizedTest(name = "{index}: addNullElement – {0}")
//     @MethodSource("provideAddNullElement")
//     void addNullElement(String description, String event, List<String> expected) {
//         buffer.add(event);
//         assertEquals(expected, buffer.asList(), description);
//     }

//     @ParameterizedTest(name = "{index}: addWithSizeOneBuffer – {0}")
//     @MethodSource("provideAddWithSizeOneBuffer")
//     void addWithSizeOneBuffer(String description, String event, List<String> expected) {
//         CyclicBuffer<String> oneSlot = new CyclicBuffer<>(1);
//         oneSlot.add(event);
//         assertEquals(expected, oneSlot.asList(), description);
//     }

//     @ParameterizedTest(name = "{index}: addWrapAroundIndices – {0}")
//     @MethodSource("provideAddWrapAroundIndices")
//     void addWrapAroundIndices(String description, String event, int expectedLast, int expectedFirst, int expectedNumElems) throws Exception {
//         buffer.add(event);
//         Field lastField = CyclicBuffer.class.getDeclaredField("last");
//         Field firstField = CyclicBuffer.class.getDeclaredField("first");
//         Field numElemsField = CyclicBuffer.class.getDeclaredField("numElems");
//         lastField.setAccessible(true);
//         firstField.setAccessible(true);
//         numElemsField.setAccessible(true);
//         int actualLast = (int) lastField.get(buffer);
//         int actualFirst = (int) firstField.get(buffer);
//         int actualNumElems = (int) numElemsField.get(buffer);
//         assertEquals(expectedLast, actualLast, () -> "After adding " + event + ", expected last=" + expectedLast + " but was " + actualLast);
//         assertEquals(expectedFirst, actualFirst, () -> "After adding " + event + ", expected first=" + expectedFirst + " but was " + actualFirst);
//         assertEquals(expectedNumElems, actualNumElems, () -> "After adding " + event + ", expected numElems=" + expectedNumElems + " but was " + actualNumElems);
//     }

//     @Test
//     void addWhenArrayIsNull_throwsNPE() throws Exception {
//         Field eaField = CyclicBuffer.class.getDeclaredField("ea");
//         eaField.setAccessible(true);
//         eaField.set(buffer, null);
//         assertThrows(NullPointerException.class, () -> buffer.add("A"));
//     }

//     @Test
//     void addWhenMaxSizeIsZero_throwsAIOOBE() {
//         CyclicBuffer<String> zeroSize = new CyclicBuffer<>(0);
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> zeroSize.add("A"));
//     }

//     @Test
//     void addWhenMaxSizeIsNegative_throwsNegativeArraySize() {
//         assertThrows(NegativeArraySizeException.class, () -> new CyclicBuffer<String>(-1));
//     }

//     @Test
//     void addWhenInternalIndicesOverflow_throwsAIOOBE() throws Exception {
//         CyclicBuffer<String> overflowBuf = new CyclicBuffer<>(3);
//         Field lastField = CyclicBuffer.class.getDeclaredField("last");
//         lastField.setAccessible(true);
//         lastField.setInt(overflowBuf, Integer.MAX_VALUE);
//         assertThrows(ArrayIndexOutOfBoundsException.class, () -> overflowBuf.add("A"));
//     }

    /**
     * Initialise the internal storage array.
     *
     * @param size the size of the array to allocate.
     */
//     @SuppressWarnings("unchecked")
//     private void init(int size) {
//         // The generic array creation idiom.
//         ea = (E[]) new Object[size];
//         first = 0;
//         last = 0;
//         numElems = 0;
//     }
}