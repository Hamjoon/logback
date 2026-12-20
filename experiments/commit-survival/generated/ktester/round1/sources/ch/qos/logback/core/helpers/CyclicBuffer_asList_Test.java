package ch.qos.logback.core.helpers;

import java.util.ArrayList;
import java.util.List;

// @ExtendWith(MockitoExtension.class)
class CyclicBufferAsListTest {

    private CyclicBuffer<String> buffer;

    /**
     * maximum number of elements the buffer can hold
     */
    private int maxSize;

    /**
     * index of the oldest element
     */
    private int start;

    /**
     * number of logical elements currently stored (may be ≤ maxSize)
     */
    private int numElems;

//     @BeforeEach
    void setupBeforeEach() {
        // default buffer (size 3) – tests that need a different size will create their own instance
        buffer = new CyclicBuffer<>(3);
    }

//     @AfterEach
    void teardownAfterEach() {
        // clear the buffer to avoid any side‑effects between tests
        buffer.clear();
    }

    /**
     * Provides scenarios for wrap‑around tests.
     */
//     private static Stream<Arguments> provideWrapAroundScenarios() {
//         return Stream.of(// size 4, add 1..6 => last 4 elements are 3,4,5,6
//         Arguments.of(4, Arrays.asList(1, 2, 3, 4, 5, 6), Arrays.asList(3, 4, 5, 6)), // size 2, add 10,20,30 => last 2 elements are 20,30
//         Arguments.of(2, Arrays.asList(10, 20, 30), Arrays.asList(20, 30)));
//     }

    /**
     * Adds an element to the buffer. If the buffer is already full the oldest
     * element is overwritten.
     *
     * @param e element to add
     */
//     public void add(E e) {
//         if (numElems < maxSize) {
//             // still space – place after the newest element
//             int idx = (start + numElems) % maxSize;
//             buffer[idx] = e;
//             numElems++;
//         } else {
//             // buffer full – overwrite the oldest and move start forward
//             buffer[start] = e;
//             start = (start + 1) % maxSize;
//             // numElems stays equal to maxSize
//         }
//     }

    /**
     * Returns the number of logical elements currently stored.
     *
     * @return current length
     */
    public int length() {
        return numElems;
    }

    /**
     * Clears the buffer, removing all stored elements.
     */
//     public void clear() {
//         // Not strictly necessary to null out the array, but it helps GC.
//         for (int i = 0; i < maxSize; i++) {
//             buffer[i] = null;
//         }
//         start = 0;
//         numElems = 0;
//     }

    /**
     * Returns a **new** list containing the elements in logical order
     * (oldest → newest).  If the internal state is corrupted (i.e.
     * {@code numElems > maxSize}) an {@link IndexOutOfBoundsException} is
     * thrown.
     *
     * @return a copy of the buffer's contents
     */
//     public List<E> asList() {
//         if (numElems > maxSize) {
//             throw new IndexOutOfBoundsException("numElems (" + numElems + ") exceeds maxSize (" + maxSize + ")");
//         }
//         List<E> result = new ArrayList<>(numElems);
//         for (int i = 0; i < numElems; i++) {
//             int idx = (start + i) % maxSize;
//             result.add(buffer[idx]);
//         }
//         return result;
//     }

//     @Test
//     void asListWhenBufferIsEmpty() {
//         assertEquals(0, buffer.length(), "Buffer should be empty initially");
//         List<String> result = buffer.asList();
//         assertTrue(result.isEmpty(), "asList() should return an empty list for an empty buffer");
//     }

//     @Test
//     void asListWhenBufferIsPartiallyFilled() {
//         buffer.add("zero");
//         buffer.add("one");
//         assertEquals(2, buffer.length());
//         List<String> result = buffer.asList();
//         List<String> expected = Arrays.asList("zero", "one");
//         assertEquals(expected, result);
//     }

//     @Test
//     void asListWhenBufferIsFullAndWrapsAround() {
//         buffer.add("zero");
//         buffer.add("one");
//         // buffer now full (size = 3)
//         buffer.add("two");
//         // overwrites "zero"
//         buffer.add("three");
//         List<String> expected = Arrays.asList("one", "two", "three");
//         assertEquals(expected, buffer.asList());
//     }

//     @Test
//     void asListReturnsANewListInstance() {
//         buffer.add("alpha");
//         buffer.add("beta");
//         List<String> listCopy = buffer.asList();
//         // mutate the copy
//         listCopy.add("gamma");
//         assertEquals(2, buffer.length(), "Modifying the list returned by asList() must not affect the buffer");
//         List<String> expected = Arrays.asList("alpha", "beta");
//         assertEquals(expected, buffer.asList(), "Buffer contents should remain unchanged");
//     }

//     @Test
//     void asListPartialBufferWithoutWrapAround() {
//         CyclicBuffer<String> buf = new CyclicBuffer<>(5);
//         buf.add("A");
//         buf.add("B");
//         buf.add("C");
//         List<String> expected = Arrays.asList("A", "B", "C");
//         assertEquals(expected, buf.asList(), "Partial buffer without wrap‑around should preserve insertion order");
//     }

//     @Test
//     void asListFullBufferWithWrapAround() {
//         CyclicBuffer<Integer> buf = new CyclicBuffer<>(5);
//         for (int i = 1; i <= 7; i++) {
//             buf.add(i);
//         }
//         List<Integer> expected = Arrays.asList(3, 4, 5, 6, 7);
//         assertEquals(expected, buf.asList(), "After wrap‑around the logical contents must be the last 5 elements");
//     }

//     @Test
//     void asListResizeLargerAfterBeingFull() {
//         CyclicBuffer<Integer> buf = new CyclicBuffer<>(5);
//         for (int i = 1; i <= 5; i++) {
//             buf.add(i);
//         }
//         // enlarge
//         buf.resize(10);
//         buf.add(6);
//         buf.add(7);
//         List<Integer> expected = Arrays.asList(1, 2, 3, 4, 5, 6, 7);
//         assertEquals(expected, buf.asList(), "Resizing larger must preserve existing order and allow new elements");
//     }

//     @Test
//     void asListResizeSmallerTruncatesOldest() {
//         CyclicBuffer<Integer> buf = new CyclicBuffer<>(10);
//         for (int i = 1; i <= 8; i++) {
//             buf.add(i);
//         }
//         // shrink
//         buf.resize(5);
//         List<Integer> expected = Arrays.asList(4, 5, 6, 7, 8);
//         assertEquals(expected, buf.asList(), "Resizing smaller must keep the most recent 'maxSize' elements");
//     }

//     @Test
//     void asListAfterClearBuffer() {
//         buffer.add("x");
//         buffer.add("y");
//         buffer.add("z");
//         assertEquals(3, buffer.length());
//         buffer.clear();
//         assertEquals(0, buffer.length(), "Buffer length should be zero after clear()");
//         List<String> result = buffer.asList();
//         assertTrue(result.isEmpty(), "asList() must return an empty list after clear()");
//     }

//     @Test
//     void asListReturnedListIsIndependentCopy() {
//         CyclicBuffer<String> buf = new CyclicBuffer<>(3);
//         buf.add("one");
//         buf.add("two");
//         buf.add("three");
//         List<String> copy = buf.asList();
//         copy.remove(0);
//         assertEquals(3, buf.length(), "Original buffer length must stay unchanged");
//         List<String> expected = Arrays.asList("one", "two", "three");
//         assertEquals(expected, buf.asList(), "Original buffer contents must stay unchanged");
//     }

//     @Test
//     void asListCorruptedStateNumElemsExceedsMaxSizeThrowsException() throws Exception {
//         CyclicBuffer<Integer> buf = new CyclicBuffer<>(5);
//         buf.add(1);
//         buf.add(2);
//         buf.add(3);
//         assertEquals(3, buf.length());
//         // Corrupt internal state via reflection
//         Field numElemsField = CyclicBuffer.class.getDeclaredField("numElems");
//         numElemsField.setAccessible(true);
//         // illegal: > maxSize
//         numElemsField.setInt(buf, 6);
//         assertThrows(IndexOutOfBoundsException.class, buf::asList, "When internal numElems exceeds maxSize, asList() should throw IndexOutOfBoundsException");
//     }

//     @ParameterizedTest(name = "{index} => maxSize={0}, adds={1}, expected={2}")
//     @MethodSource("provideWrapAroundScenarios")
//     void asListParameterizedWrapAround(int maxSize, List<Integer> adds, List<Integer> expected) {
//         CyclicBuffer<Integer> buf = new CyclicBuffer<>(maxSize);
//         adds.forEach(buf::add);
//         assertEquals(expected, buf.asList());
//     }

    /**
     * Resizes the buffer to a new capacity.
     *
     * <p>If the new size is larger, the existing elements are copied preserving
     * order and the buffer gains additional free slots.</p>
     *
     * <p>If the new size is smaller, the buffer keeps the most recent
     * {@code newSize} elements (i.e. the newest ones) and discards the older
     * ones.</p>
     *
     * @param newSize the new capacity; must be &gt; 0
     */
//     @SuppressWarnings("unchecked")
//     public void resize(int newSize) {
//         if (newSize <= 0) {
//             throw new IllegalArgumentException("newSize must be > 0");
//         }
//         if (newSize == maxSize) {
//             // nothing to do
//             return;
//         }
//         // Determine how many elements we will keep after resizing
//         int newNumElems = Math.min(numElems, newSize);
//         E[] newBuffer = (E[]) new Object[newSize];
//         // The index of the first element we need to keep (oldest among the ones we keep)
//         int firstIdx = (start + numElems - newNumElems) % maxSize;
//         if (firstIdx < 0) {
//             firstIdx += maxSize;
//         }
//         // Copy the elements we keep into the new buffer starting at index 0
//         for (int i = 0; i < newNumElems; i++) {
//             int srcIdx = (firstIdx + i) % maxSize;
//             newBuffer[i] = buffer[srcIdx];
//         }
//         // Replace internal state
//         this.buffer = newBuffer;
//         this.maxSize = newSize;
//         this.start = 0;
//         this.numElems = newNumElems;
//     }
}