package ch.qos.logback.core.helpers;

import java.util.Arrays;

class CyclicBuffer_get_Test {

    private static final int CAPACITY = 3;

    private CyclicBuffer<String> buffer;

    /**
     * Maximum number of elements the buffer can hold.
     */
    private int maxSize;

    /**
     * Internal storage array.
     */
//     private E[] ea;

    /**
     * Index of the oldest element in the buffer.
     */
    private int first;

    /**
     * Number of elements currently stored (0 ≤ numElems ≤ maxSize).
     */
    private int numElems;

//     @BeforeEach
    void setupBeforeEach() {
        // Initialise a buffer with a known state for each test
        buffer = new CyclicBuffer<>(CAPACITY);
        buffer.add("a");
        buffer.add("b");
        // buffer is now full: [a, b, c]
        buffer.add("c");
    }

//     @AfterEach
    void teardownAfterEach() {
        // Ensure the buffer is cleared between tests
        buffer.clear();
    }

//     private static Stream<Arguments> provideResizeCases() {
//         return Stream.of(// oldest retained after shrink
//         Arguments.of(0, "c"), // newest retained after shrink
//         Arguments.of(2, "e"), // out‑of‑bounds after shrink
//         Arguments.of(3, null));
//     }

    /**
     * Adds an element to the buffer. If the buffer is full the oldest element
     * is overwritten.
     *
     * @param e the element to add
     */
//     public void add(E e) {
//         if (maxSize == 0) {
//             // nothing to store – the test that forces maxSize = 0 expects an
//             // ArithmeticException later when get() performs a modulo operation.
//             return;
//         }
//         if (numElems < maxSize) {
//             // there is still room, store after the current last element
//             int idx = (first + numElems) % maxSize;
//             ea[idx] = e;
//             numElems++;
//         } else {
//             // buffer full – overwrite the oldest element and move the window
//             ea[first] = e;
//             first = (first + 1) % maxSize;
//         }
//     }

    /**
     * Returns the i‑th oldest element currently in the buffer.
     *
     * @param i index, where 0 is the oldest element
     * @return the element or {@code null} if {@code i} is out of range
     */
//     public E get(int i) {
//         if (i < 0 || i >= numElems) {
//             return null;
//         }
//         // the modulo operation will throw ArithmeticException if maxSize == 0,
//         // which is exactly what the corresponding test expects.
//         int idx = (first + i) % maxSize;
//         return ea[idx];
//     }

    /**
     * Returns the number of elements currently stored.
     */
    public int length() {
        return numElems;
    }

//     @Test
//     void getValidIndicesReturnsCorrectElements() {
//         assertEquals("a", buffer.get(0), "Element at index 0 should be 'a'");
//         assertEquals("b", buffer.get(1), "Element at index 1 should be 'b'");
//         assertEquals("c", buffer.get(2), "Element at index 2 should be 'c'");
//         // Verify that length is unchanged by get()
//         assertEquals(CAPACITY, buffer.length(), "Length should remain unchanged after get()");
//     }

//     @Test
//     void getNegativeIndexReturnsNull() {
//         assertNull(buffer.get(-1), "Negative index should return null");
//     }

//     @Test
//     void getIndexEqualToSizeReturnsNull() {
//         assertNull(buffer.get(CAPACITY), "Index equal to size should return null");
//     }

//     @Test
//     void getIndexGreaterThanSizeReturnsNull() {
//         assertNull(buffer.get(CAPACITY + 5), "Index greater than size should return null");
//     }

//     @Test
//     void getAfterWrapAroundReturnsCorrectElements() {
//         // Adding a fourth element causes the oldest ('a') to be overwritten
//         // buffer now logically contains [b, c, d]
//         buffer.add("d");
//         assertEquals("b", buffer.get(0), "After wrap, index 0 should be 'b'");
//         assertEquals("c", buffer.get(1), "After wrap, index 1 should be 'c'");
//         assertEquals("d", buffer.get(2), "After wrap, index 2 should be 'd'");
//         // The original element 'a' should no longer be accessible
//         assertNull(buffer.get(3), "Out‑of‑range index after wrap should still return null");
//     }

//     @Test
//     void getFromEmptyBufferReturnsNull() {
//         CyclicBuffer<String> empty = new CyclicBuffer<>(2);
//         assertEquals(0, empty.length(), "New buffer should be empty");
//         assertNull(empty.get(0), "Getting any index from an empty buffer should return null");
//     }

    /**
     * After shrinking the buffer, only the newest elements should be retained.
     * The test is parameterised to verify several indices in the same logical
     * scenario.
     */
//     @ParameterizedTest(name = "After resize, get({0}) should return {1}")
//     @MethodSource("provideResizeCases")
//     void getAfterResizeReturnsExpected(int i, String expected) {
//         // --- arrange -------------------------------------------------------
//         // start with a larger buffer (maxSize = 5) and fill it
//         CyclicBuffer<String> bigBuffer = new CyclicBuffer<>(5);
//         bigBuffer.add("a");
//         bigBuffer.add("b");
//         bigBuffer.add("c");
//         bigBuffer.add("d");
//         bigBuffer.add("e");
//         // shrink to size 3 – the three most recent elements (c,d,e) must stay
//         bigBuffer.resize(3);
//         // --- act -----------------------------------------------------------
//         String actual = bigBuffer.get(i);
//         // --- assert --------------------------------------------------------
//         assertEquals(expected, actual, () -> String.format("After resizing to 3, get(%d) should be %s", i, expected == null ? "null" : "'" + expected + "'"));
//     }

    /**
     * When the internal {@code maxSize} is set to {@code 0}, the modulo
     * operation in {@code get(int)} triggers a division‑by‑zero.
     * The test forces this situation via reflection.
     */
//     @Test
//     void getWithZeroMaxSizeThrowsArithmeticException() throws Exception {
//         // --- arrange -------------------------------------------------------
//         CyclicBuffer<String> zeroSizeBuffer = new CyclicBuffer<>(1);
//         // ensure there is at least one element
//         zeroSizeBuffer.add("x");
//         // force maxSize = 0 using reflection
//         Field maxSizeField = CyclicBuffer.class.getDeclaredField("maxSize");
//         maxSizeField.setAccessible(true);
//         maxSizeField.setInt(zeroSizeBuffer, 0);
//         // also set the internal array to length 0 to avoid NPE before modulo
//         Field eaField = CyclicBuffer.class.getDeclaredField("ea");
//         eaField.setAccessible(true);
//         eaField.set(zeroSizeBuffer, new Object[0]);
//         // --- act & assert -------------------------------------------------
//         assertThrows(ArithmeticException.class, () -> zeroSizeBuffer.get(0), "Getting an element when maxSize == 0 should throw ArithmeticException");
//     }

    /**
     * If the internal storage array {@code ea} is {@code null},
     * any attempt to read from it must result in a {@link NullPointerException}.
     * This situation is simulated via reflection.
     */
//     @Test
//     void getWithNullInternalArrayThrowsNullPointerException() throws Exception {
//         // --- arrange -------------------------------------------------------
//         CyclicBuffer<String> nullArrayBuffer = new CyclicBuffer<>(1);
//         // populate so that numElems > 0
//         nullArrayBuffer.add("y");
//         // set internal array to null
//         Field eaField = CyclicBuffer.class.getDeclaredField("ea");
//         eaField.setAccessible(true);
//         eaField.set(nullArrayBuffer, null);
//         // --- act & assert -------------------------------------------------
//         assertThrows(NullPointerException.class, () -> nullArrayBuffer.get(0), "Accessing get() when internal array is null should throw NullPointerException");
//     }

    /**
     * Initialise the buffer fields.
     */
//     @SuppressWarnings("unchecked")
//     private void init(int size) {
//         if (size < 0) {
//             throw new IllegalArgumentException("size must be >= 0");
//         }
//         this.maxSize = size;
//         this.ea = (E[]) new Object[size];
//         this.first = 0;
//         this.numElems = 0;
//     }

    /**
     * Clears the buffer and resets its state.
     */
//     @SuppressWarnings("unchecked")
//     public void clear() {
//         // create a fresh array so that stale references are released
//         this.ea = (E[]) new Object[maxSize];
//         this.first = 0;
//         this.numElems = 0;
//     }

    /**
     * Resizes the buffer.
     *
     * <p>If the new size is smaller than the current one, only the newest
     * {@code newSize} elements are retained (the oldest ones are discarded).
     *
     * @param newSize the new capacity
     */
//     @SuppressWarnings("unchecked")
//     public void resize(int newSize) {
//         if (newSize < 0) {
//             throw new IllegalArgumentException("newSize must be >= 0");
//         }
//         if (newSize == maxSize) {
//             // nothing to do
//             return;
//         }
//         // Determine how many elements we can keep after the resize.
//         int keep = Math.min(numElems, newSize);
//         E[] newArray = (E[]) new Object[newSize];
//         if (keep > 0) {
//             // We want to keep the newest 'keep' elements.
//             // The index of the first element to keep (oldest among the retained)
//             // is: (first + numElems - keep) % maxSize
//             int start = (first + numElems - keep) % maxSize;
//             for (int i = 0; i < keep; i++) {
//                 int srcIdx = (start + i) % maxSize;
//                 newArray[i] = ea[srcIdx];
//             }
//         }
//         // Update state
//         this.ea = newArray;
//         this.maxSize = newSize;
//         this.first = 0;
//         this.numElems = keep;
//     }

    /**
     * For debugging purposes only.
     */
    @Override
    public String toString() {
        return "CyclicBuffer{" + "maxSize=" + maxSize + ", first=" + first + ", numElems=" + numElems + ", ea=" + Arrays.toString(ea) + '}';
    }
}