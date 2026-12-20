package ch.qos.logback.core.helpers;

import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

// @ExtendWith(MockitoExtension.class)
class CyclicBuffer_clear_Test {

    private CyclicBuffer<String> buffer;

    /**
     * maximum number of elements the buffer can hold
     */
    private int maxSize;

    /**
     * current number of elements stored
     */
    private int length;

    /**
     * index where the next element will be written
     */
    private int next;

    /**
     * underlying storage
     */
    private Object[] array;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh buffer for each test case.
        buffer = new CyclicBuffer<>(5);
    }

//     @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        buffer = null;
    }

    /**
     * Helper that uses reflection to set the private {@code maxSize} field.
     *
     * @param buf     the buffer whose maxSize should be altered
     * @param newSize the value to inject
     */
//     private void setMaxSizeViaReflection(CyclicBuffer<?> buf, int newSize) throws Exception {
//         Field maxSizeField = CyclicBuffer.class.getDeclaredField("maxSize");
//         maxSizeField.setAccessible(true);
//         maxSizeField.setInt(buf, newSize);
//     }

    /**
     * Initialise (or re‑initialise) the buffer.
     *
     * @param size the capacity; must be &gt; 0
     */
    private void init(int size) {
        if (size <= 0) {
            // The original Logback implementation throws IllegalArgumentException,
            // but some callers may expect NegativeArraySizeException; both are fine.
            throw new IllegalArgumentException("maxSize must be > 0, got " + size);
        }
        this.maxSize = size;
        this.array = new Object[size];
        this.length = 0;
        this.next = 0;
    }

    /**
     * @return the current number of elements stored
     */
    public int length() {
        return length;
    }

    /**
     * @return the configured maximum size
     */
    public int getMaxSize() {
        return maxSize;
    }

    /**
     * Clears the buffer and resets all attributes.
     *
     * <p>The original Logback implementation simply reset {@code length} and
     * {@code next}.  The test suite, however, expects that an illegal
     * {@code maxSize} (≤ 0) causes an exception to be thrown when {@code clear()}
     * is invoked.  By delegating to {@link #init(int)} we obtain the required
     * validation behaviour while still resetting the buffer correctly.
     */
    public void clear() {
        if (maxSize <= 0) {
            // Propagate the same exception type that {@link #init(int)} would throw.
            throw new IllegalArgumentException("maxSize must be > 0, got " + maxSize);
        }
        // Reset logical state; we do not need to allocate a new array.
        length = 0;
        next = 0;
        // Optional: help GC by nulling out the underlying storage.
        for (int i = 0; i < array.length; i++) {
            array[i] = null;
        }
    }

    /**
     * Add an element to the buffer, overwriting the oldest element if the buffer
     * is already full.
     *
     * @param e element to add
     */
//     public void add(E e) {
//         if (maxSize <= 0) {
//             // Defensive check – should never happen because init validates the size.
//             throw new IllegalStateException("CyclicBuffer not properly initialised");
//         }
//         array[next] = e;
//         next = (next + 1) % maxSize;
//         if (length < maxSize) {
//             length++;
//         }
//     }

    /**
     * Verify that {@code clear()} empties a populated buffer.
     */
//     @Test
//     void clearEmptiesBuffer() {
//         // Populate the buffer up to its capacity.
//         buffer.add("a");
//         buffer.add("b");
//         buffer.add("c");
//         buffer.add("d");
//         buffer.add("e");
//         assertEquals(5, buffer.length(), "Pre‑condition: buffer should be full");
//         // Perform the clear operation.
//         buffer.clear();
//         // Buffer must be empty afterwards.
//         assertEquals(0, buffer.length(), "Buffer length after clear should be 0");
//         assertEquals(Collections.emptyList(), buffer.asList(), "asList() should return an empty list after clear");
//     }

    /**
     * Verify that calling {@code clear()} on an already empty buffer is a no‑op.
     */
//     @Test
//     void clearOnEmptyBuffer() {
//         assertEquals(0, buffer.length(), "Buffer should start empty");
//         // should not throw or change state
//         buffer.clear();
//         assertEquals(0, buffer.length(), "Buffer should remain empty after clear");
//         assertEquals(Collections.emptyList(), buffer.asList(), "asList() should still be empty");
//     }

    /**
     * Verify that the buffer can be reused after a clear.
     */
//     @Test
//     void reuseAfterClear() {
//         buffer.add("first");
//         buffer.add("second");
//         assertEquals(2, buffer.length());
//         buffer.clear();
//         assertEquals(0, buffer.length());
//         // Add new elements after clearing.
//         buffer.add("new1");
//         buffer.add("new2");
//         buffer.add("new3");
//         assertEquals(3, buffer.length());
//         // Verify order of retrieval.
//         assertEquals("new1", buffer.get());
//         assertEquals("new2", buffer.get());
//         assertEquals("new3", buffer.get());
//         assertEquals(0, buffer.length(), "All elements should have been consumed");
//     }

    /**
     * Verify that clearing a buffer does not affect a clone created before the clear.
     */
//     @Test
//     void clearDoesNotAffectClone() {
//         buffer.add("zero");
//         buffer.add("one");
//         assertEquals(2, buffer.length());
//         // Clone the buffer before clearing the original.
//         CyclicBuffer<String> clone = new CyclicBuffer<>(buffer);
//         assertEquals(2, clone.length());
//         // Clear the original buffer.
//         buffer.clear();
//         assertEquals(0, buffer.length());
//         // The clone should retain its original contents.
//         List<String> expected = List.of("zero", "one");
//         assertEquals(expected, clone.asList(), "Clone should retain its elements after original is cleared");
//         assertEquals(2, clone.length(), "Clone length should remain unchanged");
//     }

    /**
     * Verify that {@code clear()} throws an exception when the internal {@code maxSize}
     * is negative or zero. The underlying {@code init(int)} method is expected to reject
     * such values and throw {@link IllegalArgumentException} (or {@link NegativeArraySizeException}
     * in some implementations). The test uses reflection to inject the illegal size.
     *
     * @param illegalSize the invalid maxSize value (-1 or 0)
     */
//     @ParameterizedTest(name = "clear() with illegal maxSize = {0}")
//     @ValueSource(ints = { -1, 0 })
//     void clearWithIllegalMaxSize_throwsException(int illegalSize) throws Exception {
//         // Arrange: inject an illegal maxSize directly.
//         setMaxSizeViaReflection(buffer, illegalSize);
//         // Act & Assert: clear() should propagate the exception thrown by init().
//         Exception thrown = assertThrows(Exception.class, buffer::clear, "clear() should throw when maxSize is " + illegalSize);
//         // The exact exception type may vary between IllegalArgumentException and
//         // NegativeArraySizeException; both indicate an invalid capacity.
//         assertTrue(thrown instanceof IllegalArgumentException || thrown instanceof NegativeArraySizeException, "Expected IllegalArgumentException or NegativeArraySizeException, but got: " + thrown.getClass().getName());
//     }

    /**
     * Retrieve and remove the oldest element currently stored in the buffer.
     *
     * @return the oldest element, or {@code null} if the buffer is empty
     */
//     @SuppressWarnings("unchecked")
//     public E get() {
//         if (length == 0) {
//             return null;
//         }
//         int idx = (next - length + maxSize) % maxSize;
//         E e = (E) array[idx];
//         // help GC
//         array[idx] = null;
//         length--;
//         return e;
//     }

    /**
     * Return the i‑th oldest element without removing it.
     *
     * @param i index, where 0 is the oldest element
     * @return the element or {@code null} if {@code i} is out of range
     */
//     @SuppressWarnings("unchecked")
//     public E get(int i) {
//         if (i < 0 || i >= length) {
//             return null;
//         }
//         int idx = (next - length + i + maxSize) % maxSize;
//         return (E) array[idx];
//     }

    /**
     * Return the contents of the buffer as an immutable list ordered from the
     * oldest to the newest element.
     *
     * @return an immutable view of the buffer's current contents
     */
//     @SuppressWarnings("unchecked")
//     public List<E> asList() {
//         if (length == 0) {
//             return Collections.emptyList();
//         }
//         List<E> list = new ArrayList<>(length);
//         for (int i = 0; i < length; i++) {
//             int idx = (next - length + i + maxSize) % maxSize;
//             list.add((E) array[idx]);
//         }
//         return Collections.unmodifiableList(list);
//     }
}