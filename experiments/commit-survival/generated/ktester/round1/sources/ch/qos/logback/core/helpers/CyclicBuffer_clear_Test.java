package ch.qos.logback.core.helpers;

class CyclicBuffer_clear_Test implements Cloneable {

    /**
     *  Size used for all test instances.
     * //import ch.qos.logback.core.util.StatusPrinter;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.api.Disabled;
     * import org.junit.jupiter.api.AfterEach;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.api.Test;
     * import java.lang.reflect.Field;
     */
    private static final int BUFFER_CAPACITY = 3;

    /**
     * Buffer instance created before each test.
     */
    private CyclicBuffer<String> buffer;

    /**
     * Default buffer capacity used by most tests.
     */
    private static final int DEFAULT_CAPACITY = 3;

    /**
     * Maximum number of elements the buffer can hold.
     */
    private int maxSize;

    /**
     * Index of the first (oldest) element.
     */
    int first;

    /**
     * Index of the next slot to write (i.e. one past the last element).
     */
    int last;

    /**
     * Current number of elements stored.
     */
    int numElems;

    /**
     * Internal storage – deliberately an {@code Object[]} to avoid generic‑array casts.
     */
    Object[] ea;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh buffer for every test method.
        buffer = new CyclicBuffer<>(BUFFER_CAPACITY);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no stray state leaks between tests.
        buffer = null;
    }

    /**
     * Asserts that the buffer contains the expected number of elements.
     */
//     private void assertSize(int expected) {
//         assertEquals(expected, buffer.length(), () -> "Expected buffer size " + expected + " but was " + buffer.length());
//     }

    /**
     * Asserts the internal indices and array length of the buffer.
     */
//     private void assertInternalState(int expectedFirst, int expectedLast, int expectedNumElems, int expectedArrayLength) {
//         assertEquals(expectedFirst, buffer.first, () -> "first index mismatch");
//         assertEquals(expectedLast, buffer.last, () -> "last index mismatch");
//         assertEquals(expectedNumElems, buffer.numElems, () -> "numElems mismatch");
//         assertNotNull(buffer.ea, "Internal array should not be null");
//         assertEquals(expectedArrayLength, buffer.ea.length, () -> "Internal array length mismatch");
//     }

    /**
     * Initialise (or re‑initialise) the internal array and indices.
     *
     * @param maxSize the capacity to initialise to
     */
    private void init(int maxSize) {
        this.maxSize = maxSize;
        if (maxSize == 0) {
            this.ea = new Object[0];
        } else {
            this.ea = new Object[maxSize];
        }
        this.first = 0;
        this.last = 0;
        this.numElems = 0;
    }

    /**
     * Return the current number of stored elements.
     */
    public int length() {
        return numElems;
    }

    /**
     * Return the configured maximum size.
     */
    public int getMaxSize() {
        return maxSize;
    }

    /**
     * Clear the buffer and reset all attributes.
     *
     * @throws NullPointerException if the internal array has been set to {@code null}
     *                               via reflection (as exercised by the test suite)
     */
    public void clear() {
        if (ea == null) {
            throw new NullPointerException("Internal array is null");
        }
        init(maxSize);
    }

    /**
     * Adds an element to the buffer, overwriting the oldest element if the
     * buffer is full.
     *
     * @param e the element to add (may be {@code null})
     */
//     public void add(E e) {
//         if (maxSize == 0) {
//             // zero‑size buffer silently discards everything
//             return;
//         }
//         ea[last] = e;
//         last = (last + 1) % maxSize;
//         if (numElems < maxSize) {
//             numElems++;
//         } else {
//             // buffer is full – advance the first pointer as well
//             first = (first + 1) % maxSize;
//         }
//     }

    /**
     * Resizes the buffer. If the new size is smaller than the current number
     * of elements, the oldest elements are discarded.
     *
     * @param newSize the new capacity; must be non‑negative
     * @throws IllegalArgumentException if {@code newSize} is negative
     */
//     public void resize(int newSize) {
//         if (newSize < 0) {
//             throw new IllegalArgumentException("The maxSize argument (" + newSize + ") is not a positive integer.");
//         }
//         if (newSize == maxSize) {
//             return;
//         }
//         // Preserve existing elements in order
//         Object[] old = this.ea;
//         int oldNum = this.numElems;
//         int oldFirst = this.first;
//         // If the old array is empty we can simply re‑initialise
//         if (old.length == 0) {
//             init(newSize);
//             return;
//         }
//         init(newSize);
//         int elementsToCopy = Math.min(oldNum, newSize);
//         for (int i = 0; i < elementsToCopy; i++) {
//             int srcIdx = (oldFirst + oldNum - elementsToCopy + i) % old.length;
//             @SuppressWarnings("unchecked")
//             E element = (E) old[srcIdx];
//             add(element);
//         }
//     }

//     @Test
//     void clearEmptiesPopulatedBuffer() {
//         // given: a buffer filled to capacity
//         buffer.add("first");
//         buffer.add("second");
//         buffer.add("third");
//         assertSize(3);
//         // when: clear is invoked
//         buffer.clear();
//         // then: the buffer reports size zero and maxSize is unchanged
//         assertSize(0);
//         assertEquals(BUFFER_CAPACITY, buffer.getMaxSize(), "clear() must not modify the configured maxSize");
//     }

//     @Test
//     void clearAllowsReuseAfterEmptying() {
//         // given: a buffer with two elements
//         buffer.add("a");
//         buffer.add("b");
//         assertSize(2);
//         // when: clear is called
//         buffer.clear();
//         assertSize(0);
//         // and: new elements are added again
//         buffer.add("x");
//         assertSize(1);
//         buffer.add("y");
//         assertSize(2);
//         buffer.add("z");
//         assertSize(3);
//         // then: the buffer behaves exactly as a newly constructed one
//         assertEquals("x", buffer.get(0));
//         assertEquals("y", buffer.get(1));
//         assertEquals("z", buffer.get(2));
//     }

//     @Test
//     void clearOnAlreadyEmptyBufferDoesNothing() {
//         // given: a freshly created (empty) buffer
//         assertSize(0);
//         // when: clear is invoked
//         buffer.clear();
//         // then: size remains zero and no exception is thrown
//         assertSize(0);
//         assertEquals(BUFFER_CAPACITY, buffer.getMaxSize(), "maxSize must stay constant even when clear() is called on an empty buffer");
//     }

//     @Test
//     void clearDoesNotAffectClonedBuffer() {
//         // given: a buffer with two elements and a clone
//         buffer.add("one");
//         buffer.add("two");
//         CyclicBuffer<String> clone = new CyclicBuffer<>(buffer);
//         // when: the original buffer is cleared
//         buffer.clear();
//         // then: the clone still contains its original elements
//         assertEquals(2, clone.length());
//         assertEquals("one", clone.get(0));
//         assertEquals("two", clone.get(1));
//         // and: the original buffer is empty
//         assertSize(0);
//     }

//     @Test
//     void clearAfterResizeToLargerSize() {
//         int newSize = 8;
//         buffer.resize(newSize);
//         buffer.add("a");
//         buffer.add("b");
//         assertSize(2);
//         assertEquals(newSize, buffer.getMaxSize());
//         buffer.clear();
//         assertSize(0);
//         assertInternalState(0, 0, 0, newSize);
//         assertEquals(newSize, buffer.getMaxSize(), "maxSize must stay equal to the resized value after clear()");
//     }

//     @Test
//     void clearAfterResizeToSmallerSize() {
//         // start with a larger buffer, then shrink
//         CyclicBuffer<String> big = new CyclicBuffer<>(10);
//         big.add("x");
//         big.add("y");
//         big.add("z");
//         // shrink, discarding possible overflow
//         big.resize(4);
//         assertEquals(4, big.getMaxSize());
//         big.clear();
//         assertSize(0);
//         assertInternalState(0, 0, 0, 4);
//         assertEquals(4, big.getMaxSize(), "maxSize must remain the reduced size after clear()");
//     }

//     @Test
//     void clearWhenBufferExactlyFull() {
//         buffer.add("1");
//         buffer.add("2");
//         // buffer is now full
//         buffer.add("3");
//         assertSize(3);
//         // last wraps to 0
//         assertInternalState(0, 0, 3, BUFFER_CAPACITY);
//         buffer.clear();
//         assertSize(0);
//         assertInternalState(0, 0, 0, BUFFER_CAPACITY);
//     }

//     @Test
//     void clearWhenBufferOverflowed() {
//         // add more than capacity to cause overwriting
//         buffer.add("a");
//         buffer.add("b");
//         buffer.add("c");
//         // overwrites "a"
//         buffer.add("d");
//         // overwrites "b"
//         buffer.add("e");
//         // still only holds maxSize elements
//         assertSize(3);
//         // first points to "c"
//         assertInternalState(2, 2, 3, BUFFER_CAPACITY);
//         buffer.clear();
//         assertSize(0);
//         assertInternalState(0, 0, 0, BUFFER_CAPACITY);
//     }

//     @Test
//     void clearIdempotentOnEmptyBuffer() {
//         // first clear
//         buffer.clear();
//         assertSize(0);
//         assertInternalState(0, 0, 0, BUFFER_CAPACITY);
//         // second clear – should be a no‑op
//         buffer.clear();
//         assertSize(0);
//         assertInternalState(0, 0, 0, BUFFER_CAPACITY);
//     }

//     @Test
//     void clearIdempotentAfterPopulatedBuffer() {
//         buffer.add("x");
//         buffer.add("y");
//         // first clear
//         buffer.clear();
//         assertSize(0);
//         assertInternalState(0, 0, 0, BUFFER_CAPACITY);
//         // second clear – still a no‑op
//         buffer.clear();
//         assertSize(0);
//         assertInternalState(0, 0, 0, BUFFER_CAPACITY);
//     }

//     @Test
//     void clearWithZeroMaxSize() {
//         CyclicBuffer<String> zero = new CyclicBuffer<>(0);
//         // buffer should be empty already
//         assertSize(0);
//         assertEquals(0, zero.getMaxSize());
//         assertInternalState(0, 0, 0, 0);
//         zero.clear();
//         assertSize(0);
//         assertEquals(0, zero.getMaxSize());
//         assertInternalState(0, 0, 0, 0);
//     }

//     @Test
//     void clearAfterAddingNullElements() {
//         buffer.add(null);
//         buffer.add(null);
//         buffer.add(null);
//         assertSize(3);
//         assertInternalState(0, 0, 3, BUFFER_CAPACITY);
//         buffer.clear();
//         assertSize(0);
//         assertInternalState(0, 0, 0, BUFFER_CAPACITY);
//     }

//     @Test
//     void clearAfterCustomMaxSizeConstruction() {
//         int customSize = 15;
//         CyclicBuffer<String> custom = new CyclicBuffer<>(customSize);
//         custom.add("a");
//         custom.add("b");
//         assertSize(2);
//         assertEquals(customSize, custom.getMaxSize());
//         custom.clear();
//         assertSize(0);
//         assertInternalState(0, 0, 0, customSize);
//         assertEquals(customSize, custom.getMaxSize(), "custom maxSize must be preserved after clear()");
//     }

//     @Test
//     void clearWithNegativeMaxSizeThrows() throws Exception {
//         // Use reflection to force a negative maxSize
//         Field maxSizeField = CyclicBuffer.class.getDeclaredField("maxSize");
//         maxSizeField.setAccessible(true);
//         maxSizeField.setInt(buffer, -3);
//         // Expect NegativeArraySizeException when clear() tries to init(-3)
//         assertThrows(NegativeArraySizeException.class, buffer::clear, "clear() should propagate NegativeArraySizeException for negative maxSize");
//     }

//     @Test
//     @Disabled("Running this test would likely exhaust JVM memory and abort the test suite.")
//     void clearWithExcessivelyLargeMaxSizeThrowsOutOfMemoryError() throws Exception {
//         Field maxSizeField = CyclicBuffer.class.getDeclaredField("maxSize");
//         maxSizeField.setAccessible(true);
//         maxSizeField.setInt(buffer, Integer.MAX_VALUE);
//         assertThrows(OutOfMemoryError.class, buffer::clear, "clear() should propagate OutOfMemoryError when allocating a huge array");
//     }

//     @Test
//     void clearWhenInternalArrayIsNullThrowsNPE() throws Exception {
//         // Force internal array to null
//         Field eaField = CyclicBuffer.class.getDeclaredField("ea");
//         eaField.setAccessible(true);
//         eaField.set(buffer, null);
//         assertThrows(NullPointerException.class, buffer::clear, "clear() should throw NullPointerException when internal array is null");
//     }

//     @Test
//     void clearAfterFailedNegativeResizeDoesNotThrow() {
//         // resize(-1) is expected to throw IllegalArgumentException
//         assertThrows(IllegalArgumentException.class, () -> buffer.resize(-1), "resize(-1) should throw IllegalArgumentException");
//         // After the failed resize, clear() must still work normally
//         assertDoesNotThrow(() -> buffer.clear(), "clear() must not re‑throw after a failed resize");
//         assertSize(0);
//         assertInternalState(0, 0, 0, BUFFER_CAPACITY);
//     }

    /**
     * Returns the i‑th oldest element currently in the buffer.
     *
     * @param i index where {@code 0} is the oldest element
     * @return the element or {@code null} if {@code i} is out of range
     */
//     @SuppressWarnings("unchecked")
//     public E get(int i) {
//         if (i < 0 || i >= numElems) {
//             return null;
//         }
//         int idx = (first + i) % maxSize;
//         return (E) ea[idx];
//     }

    /**
     * Creates a shallow clone of this buffer.
     *
     * @return a clone with its own backing array
     */
//     @Override
//     @SuppressWarnings("unchecked")
//     public CyclicBuffer<E> clone() {
//         try {
//             CyclicBuffer<E> copy = (CyclicBuffer<E>) super.clone();
//             if (this.ea != null) {
//                 copy.ea = this.ea.clone();
//             }
//             return copy;
//         } catch (CloneNotSupportedException e) {
//             // This should never happen because we implement Cloneable
//             throw new AssertionError(e);
//         }
//     }
}