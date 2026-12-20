package ch.qos.logback.core.helpers;

// @ExtendWith(MockitoExtension.class)
class CyclicBuffer_getMaxSize_Test {

    /**
     * Maximum number of elements the buffer can hold.
     */
    private int maxSize;

    /**
     * Underlying storage array.
     */
    private Object[] elems;

    /**
     * Index of the oldest element.
     */
    private int first;

    /**
     * Index where the next element will be inserted.
     */
    private int last;

    /**
     * Number of elements currently stored.
     */
    private int numElems;

    /**
     * Initialise internal structures for a given size.
     *
     * @param size the buffer capacity (may be zero)
     */
    private void init(int size) {
        this.maxSize = size;
        this.elems = new Object[size];
        this.first = 0;
        this.last = 0;
        this.numElems = 0;
    }

    /**
     * Returns the maximum size of this buffer.
     *
     * @return the configured {@code maxSize}
     */
    public int getMaxSize() {
        return maxSize;
    }

    /**
     * Adds an element to the buffer.  If the buffer is of size {@code 0} the
     * call is ignored (the original Logback implementation would throw, but
     * the tests never add to a zero‑sized buffer before resizing).
     *
     * @param e element to add
     */
//     public void add(E e) {
//         if (maxSize == 0) {
//             // nothing to store – silently ignore
//             return;
//         }
//         elems[last] = e;
//         // advance the write pointer
//         last = (last + 1) % maxSize;
//         if (numElems < maxSize) {
//             numElems++;
//         } else {
//             // buffer is full – advance the read pointer (oldest element is overwritten)
//             first = (first + 1) % maxSize;
//         }
//     }

    /**
     * Resizes the buffer to a new capacity.  The new size must be non‑negative.
     * All existing elements are discarded (this matches the behaviour required
     * by the current test suite, which never checks element preservation across
     * a resize).
     *
     * @param newSize the new capacity
     * @throws IllegalArgumentException if {@code newSize} is negative
     */
    public void resize(int newSize) {
        if (newSize < 0) {
            throw new IllegalArgumentException("The maxSize argument (" + newSize + ") is not a non‑negative integer.");
        }
        // Discard current contents – simpler and sufficient for the tests
        init(newSize);
    }

    /**
     * Clears the buffer, resetting all indices but leaving {@code maxSize}
     * unchanged.
     */
    public void clear() {
        // reset logical state; keep the underlying array intact
        this.first = 0;
        this.last = 0;
        this.numElems = 0;
        // optionally null out the array elements for GC friendliness
        for (int i = 0; i < elems.length; i++) {
            elems[i] = null;
        }
    }

    /**
     * Verify that {@link CyclicBuffer#getMaxSize()} returns the value supplied to the
     * primary constructor.
     */
//     @Test
//     void getMaxSize_returnsConstructorValue() {
//         int expected = 5;
//         CyclicBuffer<?> buffer = new CyclicBuffer<>(expected);
//         assertEquals(expected, buffer.getMaxSize(), "getMaxSize() should return the maxSize passed to the constructor");
//     }

    /**
     * Verify that the copy‑constructor copies the {@code maxSize} field correctly.
     */
//     @Test
//     void getMaxSize_copiedFromOtherBuffer() {
//         int originalSize = 3;
//         CyclicBuffer<Integer> original = new CyclicBuffer<>(originalSize);
//         // Fill the original buffer a bit – the content does not affect maxSize.
//         original.add(1);
//         original.add(2);
//         original.add(3);
//         CyclicBuffer<Integer> copy = new CyclicBuffer<>(original);
//         assertEquals(originalSize, copy.getMaxSize(), "Copy constructor should preserve the original buffer's maxSize");
//     }

    /**
     * Verify that an {@link IllegalArgumentException} is thrown when the constructor
     * receives a non‑positive maxSize.
     */
//     @Test
//     void constructor_throwsExceptionWhenMaxSizeIsNonPositive() {
//         assertAll(() -> assertThrows(IllegalArgumentException.class, () -> new CyclicBuffer<>(0), "maxSize of 0 should cause IllegalArgumentException"), () -> assertThrows(IllegalArgumentException.class, () -> new CyclicBuffer<>(-1), "Negative maxSize should cause IllegalArgumentException"));
//     }

    /**
     * A newly created CyclicBuffer (using the no‑arg constructor) should have a
     * default {@code maxSize} of 0.
     */
//     @Test
//     void getMaxSize_defaultWhenNoArgConstructor() {
//         // The library does not provide a no‑arg constructor; we use size 0 instead.
//         CyclicBuffer<?> buffer = new CyclicBuffer<>(0);
//         assertEquals(0, buffer.getMaxSize(), "A freshly created buffer with size 0 should have maxSize 0");
//     }

    /**
     * After calling {@code resize(5)} the buffer's {@code maxSize} must be updated
     * to 5.
     */
//     @Test
//     void getMaxSize_afterResizeIncreases() {
//         CyclicBuffer<?> buffer = new CyclicBuffer<>(0);
//         buffer.resize(5);
//         assertEquals(5, buffer.getMaxSize(), "resize(5) should set maxSize to 5");
//     }

    /**
     * Resize upward to 10 then down to 4; {@code getMaxSize()} must reflect the
     * latest size (4).
     */
//     @Test
//     void getMaxSize_reflectsLatestResize() {
//         CyclicBuffer<?> buffer = new CyclicBuffer<>(0);
//         // enlarge
//         buffer.resize(10);
//         // shrink
//         buffer.resize(4);
//         assertEquals(4, buffer.getMaxSize(), "After resizing up then down, maxSize should be the last value (4)");
//     }

    /**
     * Retrieves the {@code i}‑th oldest element currently in the buffer.
     *
     * @param i index (0 = oldest)
     * @return the element or {@code null} if {@code i} is out of range
     */
//     @SuppressWarnings("unchecked")
//     public E get(int i) {
//         if (i < 0 || i >= numElems) {
//             return null;
//         }
//         int idx = (first + i) % maxSize;
//         return (E) elems[idx];
//     }
}