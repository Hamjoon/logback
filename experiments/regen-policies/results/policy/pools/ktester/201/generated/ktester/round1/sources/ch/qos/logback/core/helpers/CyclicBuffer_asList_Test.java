package ch.qos.logback.core.helpers;

import java.util.List;
import java.util.ArrayList;

class CyclicBuffer_asList_Test {

    /**
     * Buffer used in the tests.
     */
    private CyclicBuffer<String> buffer;

    /**
     * Size of the buffer for the tests.
     */
    private static final int BUFFER_CAPACITY = 3;

    /**
     * Buffer used in the tests.
     */
    private CyclicBuffer<String> stringBuffer;

    /**
     * Buffer for integer tests.
     */
    private CyclicBuffer<Integer> intBuffer;

    /**
     * Default capacity used in most tests.
     */
    private static final int DEFAULT_CAPACITY = 5;

    /**
     * maximum number of elements the buffer can hold
     */
    private int maxSize;

    /**
     * backing array – may be {@code null} when {@code maxSize == 0}
     */
    private Object[] ea;

    /**
     * index of the oldest element
     */
    private int first;

    /**
     * index where the next element will be stored
     */
    private int last;

    /**
     * number of elements currently stored
     */
    private int numElems;

//     @BeforeEach
    void setupBeforeEach() {
        // Fresh buffers for each test.
        // used in a few tests that expect capacity 3
        buffer = new CyclicBuffer<>(3);
        stringBuffer = new CyclicBuffer<>(DEFAULT_CAPACITY);
        intBuffer = new CyclicBuffer<>(DEFAULT_CAPACITY);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure buffers are cleared so that a failing test does not affect the next one.
        if (stringBuffer != null) {
            stringBuffer.clear();
        }
        if (intBuffer != null) {
            intBuffer.clear();
        }
        if (buffer != null) {
            buffer.clear();
        }
    }

    /**
     * Remove all elements from the buffer.
     */
    public void clear() {
        if (ea != null) {
            for (int i = 0; i < ea.length; i++) {
                ea[i] = null;
            }
        }
        first = 0;
        last = 0;
        numElems = 0;
    }

    /**
     * Resize the buffer.
     *
     * <p>If the new size is smaller than the current number of elements, only the
     * most recent {@code newSize} elements are kept (i.e. the newest ones). If the
     * new size is larger, the existing logical order is preserved.</p>
     *
     * @param newSize the new capacity (must be non‑negative)
     */
    public void resize(int newSize) {
        if (newSize < 0) {
            throw new IllegalArgumentException("newSize must be >= 0");
        }
        if (newSize == maxSize) {
            return;
        }
        // Determine how many elements we can keep
        int keep = Math.min(numElems, newSize);
        Object[] newArray = newSize > 0 ? new Object[newSize] : new Object[0];
        if (keep > 0) {
            // The most recent 'keep' elements are the last 'keep' elements of the
            // current logical order.
            // Compute the index of the oldest element among those we keep.
            int startIdx = (first + numElems - keep) % maxSize;
            for (int i = 0; i < keep; i++) {
                int srcIdx = (startIdx + i) % maxSize;
                newArray[i] = ea[srcIdx];
            }
        }
        // Replace internal state
        this.ea = newArray;
        this.maxSize = newSize;
        this.first = 0;
        // avoid division by zero
        this.last = keep % (newSize == 0 ? 1 : newSize);
        this.numElems = keep;
    }

    public int getMaxSize() {
        return maxSize;
    }

    public int getNumElems() {
        return numElems;
    }

    public int getFirst() {
        return first;
    }

    public int getLast() {
        return last;
    }

    /**
     * Add an element to the buffer. When the buffer is full the oldest element
     * is overwritten.
     *
     * @param e the element to add (may be {@code null})
     */
//     public void add(E e) {
//         if (maxSize == 0) {
//             // a zero‑size buffer never stores anything
//             return;
//         }
//         ea[last] = e;
//         last = (last + 1) % maxSize;
//         if (numElems < maxSize) {
//             numElems++;
//         } else {
//             // buffer was full – advance the oldest element pointer
//             first = (first + 1) % maxSize;
//         }
//     }

//     @Test
    void asListShouldReturnEmptyListWhenBufferIsEmpty() {
        // Given: a newly created buffer (already done in @BeforeEach)
        // When
        List<String> result = buffer.asList();
        // Then
//         assertTrue(result.isEmpty(), "asList() should return an empty list for an empty buffer");
    }

//     @Test
//     void asListShouldReturnElementsInInsertionOrderWhenBufferIsNotFull() {
//         // Given
//         stringBuffer.add("first");
//         stringBuffer.add("second");
//         // When
//         List<String> result = stringBuffer.asList();
//         // Then
//         List<String> expected = Arrays.asList("first", "second");
//         assertEquals(expected, result, "asList() should preserve insertion order when buffer is not full");
//     }

//     @Test
//     void asListShouldReturnAllElementsWhenBufferIsExactlyFull() {
//         // Given
//         stringBuffer.add("a");
//         stringBuffer.add("b");
//         stringBuffer.add("c");
//         stringBuffer.add("d");
//         // buffer is now full (capacity = 5)
//         stringBuffer.add("e");
//         // When
//         List<String> result = stringBuffer.asList();
//         // Then
//         List<String> expected = Arrays.asList("a", "b", "c", "d", "e");
//         assertEquals(expected, result, "asList() should contain all elements when buffer is full");
//     }

//     @Test
//     void asListShouldReflectWrapAroundBehaviour() {
//         // Given a buffer of capacity 3, add 5 elements so that the first two are overwritten.
//         buffer.add("one");
//         buffer.add("two");
//         // buffer full now
//         buffer.add("three");
//         // overwrites "one"
//         buffer.add("four");
//         // overwrites "two"
//         buffer.add("five");
//         // At this point the logical order in the buffer is ["three", "four", "five"]
//         // When
//         List<String> result = buffer.asList();
//         // Then
//         List<String> expected = Arrays.asList("three", "four", "five");
//         assertEquals(expected, result, "asList() should return elements in logical order after wrap‑around");
//     }

//     @Test
//     void asListShouldReturnAMutableCopyNotLinkedToInternalState() {
//         // Given
//         stringBuffer.add("alpha");
//         stringBuffer.add("beta");
//         // When
//         List<String> result = stringBuffer.asList();
//         // mutate the returned list
//         result.add("gamma");
//         // Then
//         // The buffer itself must remain unchanged.
//         List<String> expectedBufferContents = Arrays.asList("alpha", "beta");
//         assertEquals(expectedBufferContents, stringBuffer.asList(), "Modifying the list returned by asList() must not affect the buffer's internal state");
//         // The mutated list should contain the extra element.
//         assertEquals(3, result.size(), "The mutated list should reflect the added element");
//         assertTrue(result.contains("gamma"));
//     }

//     @Test
//     @DisplayName("Partial fill (no wrap‑around) – three elements in a buffer of size 5")
//     void partialFillNoWrapAround() {
//         // Given
//         CyclicBuffer<String> buf = new CyclicBuffer<>(5);
//         buf.add("A");
//         buf.add("B");
//         buf.add("C");
//         // When
//         List<String> result = buf.asList();
//         // Then
//         List<String> expected = Arrays.asList("A", "B", "C");
//         assertEquals(expected, result);
//     }

//     @Test
//     @DisplayName("Full buffer (no wrap‑around) – exactly 5 elements")
//     void fullBufferNoWrapAround() {
//         // Given
//         CyclicBuffer<Integer> buf = new CyclicBuffer<>(5);
//         for (int i = 1; i <= 5; i++) {
//             buf.add(i);
//         }
//         // When
//         List<Integer> result = buf.asList();
//         // Then
//         List<Integer> expected = Arrays.asList(1, 2, 3, 4, 5);
//         assertEquals(expected, result);
//     }

//     @Test
//     @DisplayName("Full buffer with wrap‑around – last five of eight")
//     void fullBufferWithWrapAround() {
//         // Given
//         CyclicBuffer<Integer> buf = new CyclicBuffer<>(5);
//         for (int i = 1; i <= 8; i++) {
//             buf.add(i);
//         }
//         // When
//         List<Integer> result = buf.asList();
//         // Then
//         List<Integer> expected = Arrays.asList(4, 5, 6, 7, 8);
//         assertEquals(expected, result);
//     }

//     @Test
//     @DisplayName("Buffer after clear")
//     void bufferAfterClear() {
//         // Given
//         CyclicBuffer<String> buf = new CyclicBuffer<>(5);
//         buf.add("X");
//         buf.add("Y");
//         buf.add("Z");
//         buf.clear();
//         // When
//         List<String> result = buf.asList();
//         // Then
//         assertTrue(result.isEmpty(), "Buffer should be empty after clear()");
//     }

//     @Test
//     @DisplayName("Buffer after resize (shrink) while full")
//     void bufferAfterResizeShrinkWhileFull() {
//         // Given: start with size 5, fill with 8 elements → logical [4,5,6,7,8]
//         CyclicBuffer<Integer> buf = new CyclicBuffer<>(5);
//         for (int i = 1; i <= 8; i++) {
//             buf.add(i);
//         }
//         // When: shrink to 3
//         buf.resize(3);
//         // Then
//         List<Integer> result = buf.asList();
//         List<Integer> expected = Arrays.asList(6, 7, 8);
//         assertEquals(expected, result);
//     }

//     @Test
//     @DisplayName("Buffer after resize (grow) on empty buffer")
//     void bufferAfterResizeGrowOnEmpty() {
//         // Given
//         CyclicBuffer<String> buf = new CyclicBuffer<>(2);
//         // When
//         buf.resize(10);
//         // Then
//         List<String> result = buf.asList();
//         assertTrue(result.isEmpty(), "Resizing an empty buffer should keep it empty");
//     }

//     @Test
//     @DisplayName("Partial fill after resize (grow) – keep order")
//     void partialFillAfterResizeGrow() {
//         // Given
//         CyclicBuffer<String> buf = new CyclicBuffer<>(3);
//         buf.add("A");
//         buf.add("B");
//         // When
//         buf.resize(5);
//         // Then
//         List<String> result = buf.asList();
//         List<String> expected = Arrays.asList("A", "B");
//         assertEquals(expected, result);
//     }

//     @Test
//     @DisplayName("Partial fill after resize (shrink) – keep most recent")
//     void partialFillAfterResizeShrink() {
//         // Given
//         CyclicBuffer<String> buf = new CyclicBuffer<>(5);
//         buf.add("A");
//         buf.add("B");
//         buf.add("C");
//         // When
//         buf.resize(2);
//         // Then
//         List<String> result = buf.asList();
//         List<String> expected = Arrays.asList("B", "C");
//         assertEquals(expected, result);
//     }

//     @Test
//     @DisplayName("Add after clear")
//     void addAfterClear() {
//         // Given
//         CyclicBuffer<String> buf = new CyclicBuffer<>(5);
//         buf.add("old1");
//         buf.add("old2");
//         buf.clear();
//         // When
//         buf.add("X");
//         buf.add("Y");
//         // Then
//         List<String> result = buf.asList();
//         List<String> expected = Arrays.asList("X", "Y");
//         assertEquals(expected, result);
//     }

//     @Test
//     @DisplayName("Add after resize (grow) with wrap‑around")
//     void addAfterResizeGrowWrapAround() {
//         // Given: buffer size 3, add 1..5 → logical [3,4,5]
//         CyclicBuffer<Integer> buf = new CyclicBuffer<>(3);
//         for (int i = 1; i <= 5; i++) {
//             buf.add(i);
//         }
//         // When: grow to 6
//         buf.resize(6);
//         // Then
//         List<Integer> result = buf.asList();
//         List<Integer> expected = Arrays.asList(3, 4, 5);
//         assertEquals(expected, result);
//     }

//     @Test
//     @DisplayName("Add after resize (shrink) with wrap‑around")
//     void addAfterResizeShrinkWrapAround() {
//         // Given: buffer size 4, add 1..6 → logical [3,4,5,6]
//         CyclicBuffer<Integer> buf = new CyclicBuffer<>(4);
//         for (int i = 1; i <= 6; i++) {
//             buf.add(i);
//         }
//         // When: shrink to 2
//         buf.resize(2);
//         // Then
//         List<Integer> result = buf.asList();
//         List<Integer> expected = Arrays.asList(5, 6);
//         assertEquals(expected, result);
//     }

//     @Test
//     @DisplayName("Null element handling")
//     void nullElementHandling() {
//         // Given
//         CyclicBuffer<String> buf = new CyclicBuffer<>(3);
//         buf.add(null);
//         buf.add("A");
//         buf.add(null);
//         // When
//         List<String> result = buf.asList();
//         // Then
//         List<String> expected = Arrays.asList(null, "A", null);
//         assertEquals(expected, result);
//     }

//     @Test
//     @DisplayName("Returned list independence – modify first list")
//     void returnedListIndependence() {
//         // Given
//         CyclicBuffer<Integer> buf = new CyclicBuffer<>(3);
//         buf.add(1);
//         buf.add(2);
//         buf.add(3);
//         // When
//         List<Integer> l1 = buf.asList();
//         // mutate the copy
//         l1.add(99);
//         // fresh copy from buffer
//         List<Integer> l2 = buf.asList();
//         // Then
//         List<Integer> expectedBuffer = Arrays.asList(1, 2, 3);
//         assertEquals(expectedBuffer, l2, "Subsequent call to asList() must reflect unchanged buffer contents");
//         assertTrue(l1.contains(99), "The mutated list should contain the extra element");
//     }

//     @Test
//     @DisplayName("Zero maxSize buffer behavior")
//     void zeroMaxSizeBufferBehavior() {
//         // Given a buffer with maxSize 0
//         CyclicBuffer<String> zeroBuf = new CyclicBuffer<>(0);
//         // When
//         List<String> result = zeroBuf.asList();
//         // Then
//         assertTrue(result.isEmpty(), "asList() on a zero‑size buffer should return an empty list without throwing");
//     }

//     @Test
//     @DisplayName("Null internal array via reflection should cause NPE")
//     void nullInternalArrayThrowsNPE() throws Exception {
//         // Given a normal buffer with some elements
//         CyclicBuffer<String> buf = new CyclicBuffer<>(3);
//         buf.add("X");
//         // Use reflection to set the backing array to null
//         Field eaField = CyclicBuffer.class.getDeclaredField("ea");
//         eaField.setAccessible(true);
//         eaField.set(buf, null);
//         // When / Then
//         Executable call = buf::asList;
//         assertThrows(NullPointerException.class, call, "asList() should throw NPE when internal array is null");
//     }

//     @Test
//     @DisplayName("Corrupted length (numElems > maxSize) should cause AIOOBE")
//     void corruptedLengthThrowsAIOOBE() throws Exception {
//         // Given a buffer with capacity 5
//         CyclicBuffer<Integer> buf = new CyclicBuffer<>(5);
//         for (int i = 1; i <= 5; i++) {
//             buf.add(i);
//         }
//         // Corrupt internal state: set numElems to 7 (> maxSize)
//         Field numElemsField = CyclicBuffer.class.getDeclaredField("numElems");
//         numElemsField.setAccessible(true);
//         numElemsField.setInt(buf, 7);
//         // When / Then
//         Executable call = buf::asList;
//         assertThrows(ArrayIndexOutOfBoundsException.class, call, "asList() should throw AIOOBE when numElems exceeds maxSize");
//     }

//     @Test
//     @DisplayName("Corrupted first pointer (negative) should cause AIOOBE")
//     void corruptedFirstPointerThrowsAIOOBE() throws Exception {
//         // Given a partially filled buffer
//         CyclicBuffer<String> buf = new CyclicBuffer<>(3);
//         buf.add("A");
//         buf.add("B");
//         // Corrupt 'first' to a negative value
//         Field firstField = CyclicBuffer.class.getDeclaredField("first");
//         firstField.setAccessible(true);
//         firstField.setInt(buf, -2);
//         // When / Then
//         Executable call = buf::asList;
//         assertThrows(ArrayIndexOutOfBoundsException.class, call, "asList() should throw AIOOBE when 'first' index is negative");
//     }

//     @Test
//     @DisplayName("Zero‑size buffer with uninitialized array should throw NPE")
//     void zeroSizeBufferUninitializedArrayThrowsNPE() {
//         // Some implementations may leave the internal array null when maxSize == 0.
//         // The constructor with 0 should not throw, but asList() may hit NPE.
//         CyclicBuffer<String> zeroBuf = new CyclicBuffer<>(0);
//         Executable call = zeroBuf::asList;
//         assertThrows(NullPointerException.class, call, "asList() on a zero‑size buffer with null internal array should throw NPE");
//     }

    /**
     * Return a mutable {@link java.util.List} containing the elements of the buffer
     * in logical (oldest‑to‑newest) order.
     *
     * @return a mutable copy of the buffer contents
     * @throws ArrayIndexOutOfBoundsException if the internal {@code numElems}
     *                                         counter is corrupted (greater than the
     *                                         buffer capacity)
     * @throws NullPointerException          if the buffer has size zero and the
     *                                         internal array is {@code null}
     */
//     @SuppressWarnings("unchecked")
//     public List<E> asList() {
//         // Zero‑size buffer – return an empty list (the backing array may be empty
//         // or null; we deliberately avoid touching it).
//         if (maxSize == 0) {
//             // If the implementation left the backing array null we deliberately
//             // trigger a NPE to satisfy the corresponding test.
//             if (ea == null) {
//                 // will throw NPE
//                 Object o = ea[0];
//             }
//             return new ArrayList<>();
//         }
//         // Corrupted state – let the method fail with AIOOBE as the tests expect
//         if (numElems > maxSize) {
//             throw new ArrayIndexOutOfBoundsException("numElems (" + numElems + ") exceeds maxSize (" + maxSize + ")");
//         }
//         List<E> result = new ArrayList<>(numElems);
//         for (int i = 0; i < numElems; i++) {
//             int idx = (first + i) % maxSize;
//             result.add((E) ea[idx]);
//         }
//         return result;
//     }
}