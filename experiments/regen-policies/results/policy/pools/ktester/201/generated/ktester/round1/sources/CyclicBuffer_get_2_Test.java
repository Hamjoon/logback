package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;

class CyclicBuffer_get_2_Test {

    private static final int BUFFER_SIZE = 3;

    private CyclicBuffer<String> buffer;

    @BeforeEach
    void setupBeforeEach() {
        // fresh buffer for each test; size is large enough for the custom
        // scenarios that manipulate internal indices.
        buffer = new CyclicBuffer<>(BUFFER_SIZE);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the buffer to help GC and to ensure no side‑effects between tests
        if (buffer != null) {
            buffer.clear();
        }
    }

    private void setField(String name, Object value) throws Exception {
        Field f = CyclicBuffer.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(buffer, value);
    }

    private Object getField(String name) throws Exception {
        Field f = CyclicBuffer.class.getDeclaredField(name);
        f.setAccessible(true);
        return f.get(buffer);
    }

    private void setFirst(int value) throws Exception {
        setField("first", value);
    }

    private int getFirst() throws Exception {
        return (int) getField("first");
    }

    private void setMaxSize(int value) throws Exception {
        setField("maxSize", value);
        // keep the internal array in sync with the new maxSize
        Object[] arr = getArray();
        if (arr == null || arr.length != value) {
            setField("ea", new Object[value]);
        }
    }

    private void setNumElems(int value) throws Exception {
        setField("numElems", value);
    }

    private int getNumElems() throws Exception {
        return (int) getField("numElems");
    }

    private void setArrayElement(int index, Object value) throws Exception {
        Object[] arr = getArray();
        arr[index] = value;
    }

    private Object getArrayElement(int index) throws Exception {
        Object[] arr = getArray();
        return arr[index];
    }

    /**
     * Verify that {@code get()} returns the oldest element, reduces the size
     * of the buffer and leaves the buffer in a consistent state.
     */
    @Test
    void getReducesSizeAndReturnsOldestElement() {
        buffer.add("first");
        buffer.add("second");
        assertEquals(2, buffer.length());
        String retrieved = buffer.get();
        assertEquals("first", retrieved);
        assertEquals(1, buffer.length());
        // The next call should return the second element
        assertEquals("second", buffer.get());
        assertEquals(0, buffer.length());
    }

    /**
     * When the buffer is empty, {@code get()} should return {@code null}
     * and must not change the size.
     */
    @Test
    void getOnEmptyBufferReturnsNull() {
        assertEquals(0, buffer.length());
        assertNull(buffer.get());
        assertEquals(0, buffer.length());
    }

    /**
     * Fill the buffer beyond its capacity to force the cyclic behaviour,
     * then retrieve elements to ensure the wrap‑around logic works correctly.
     */
    @Test
    void getHandlesWrapAroundCorrectly() {
        // Fill to capacity
        buffer.add("A");
        buffer.add("B");
        buffer.add("C");
        assertEquals(3, buffer.length());
        // Add one more element – this should overwrite the oldest ("A")
        buffer.add("D");
        assertEquals(3, buffer.length());
        // The buffer now contains B, C, D (in that order)
        assertEquals("B", buffer.get());
        assertEquals(2, buffer.length());
        assertEquals("C", buffer.get());
        assertEquals(1, buffer.length());
        assertEquals("D", buffer.get());
        assertEquals(0, buffer.length());
    }

    /**
     * After a {@code get()}, the slot that held the returned element must be
     * cleared. We verify this indirectly by adding a new element that would
     * occupy the same slot and then checking the order of elements.
     */
    @Test
    void getClearsSlotSoNewElementCanBeAdded() {
        buffer.add("old");
        assertEquals(1, buffer.length());
        // Remove the element – slot should be cleared internally
        assertEquals("old", buffer.get());
        assertEquals(0, buffer.length());
        // Add a new element; it should be retrievable immediately
        buffer.add("new");
        assertEquals(1, buffer.length());
        assertEquals("new", buffer.get());
        assertEquals(0, buffer.length());
    }

    /**
     * Empty buffer returns {@code null}. This is essentially the same as the
     * framework test but kept for completeness with the JSON description.
     */
    @Test
    void emptyBufferReturnsNull() {
        assertEquals(0, buffer.length());
        assertNull(buffer.get());
        assertEquals(0, buffer.length());
    }

    /**
     * Single element, no wrap‑around: first=0, maxSize=5.
     */
    @Test
    void singleElementNoWrapAround() throws Exception {
        // puts element at index 0
        buffer.add("eventA");
        assertEquals(1, getNumElems());
        String result = buffer.get();
        assertEquals("eventA", result);
        assertEquals(0, getNumElems());
        // Verify internal state: first should have advanced to 1, slot cleared
        assertEquals(1, getFirst());
        assertNull(getArrayElement(0));
    }

    /**
     * Single element, wrap‑around of {@code first} index (first == maxSize-1).
     */
    @Test
    void singleElementWrapAroundFirst() throws Exception {
        // Prepare internal state manually
        setMaxSize(5);
        setFirst(4);
        setNumElems(1);
        setArrayElement(4, "eventB");
        String result = buffer.get();
        assertEquals("eventB", result);
        assertEquals(0, getNumElems());
        // first should wrap to 0
        assertEquals(0, getFirst());
        assertNull(getArrayElement(4));
    }

    /**
     * Multiple elements, decrement and index advance without wrap.
     */
    @Test
    void multipleElementsDecrementAndAdvanceNoWrap() throws Exception {
        setMaxSize(5);
        setFirst(1);
        setNumElems(3);
        setArrayElement(1, "eventC");
        setArrayElement(2, "keep1");
        setArrayElement(3, "keep2");
        String result = buffer.get();
        assertEquals("eventC", result);
        assertEquals(2, getNumElems());
        assertEquals(2, getFirst());
        assertNull(getArrayElement(1));
    }

    /**
     * Multiple elements with wrap‑around of {@code first} index.
     */
    @Test
    void multipleElementsWrapAroundFirst() throws Exception {
        setMaxSize(5);
        setFirst(4);
        setNumElems(3);
        setArrayElement(4, "eventX");
        setArrayElement(0, "eventY");
        setArrayElement(1, "eventZ");
        String result = buffer.get();
        assertEquals("eventX", result);
        assertEquals(2, getNumElems());
        // wrapped
        assertEquals(0, getFirst());
        assertNull(getArrayElement(4));
    }

    /**
     * Full buffer, get first element and wrap {@code first}.
     */
    @Test
    void fullBufferGetFirstAndWrap() throws Exception {
        setMaxSize(4);
        setFirst(3);
        setNumElems(4);
        setArrayElement(3, "eventA");
        setArrayElement(0, "eventB");
        setArrayElement(1, "eventC");
        setArrayElement(2, "eventD");
        String result = buffer.get();
        assertEquals("eventA", result);
        assertEquals(3, getNumElems());
        // wrapped
        assertEquals(0, getFirst());
        assertNull(getArrayElement(3));
    }

    /**
     * Get after adding a {@code null} element.
     */
    @Test
    void getAfterAddingNullElement() {
        buffer.add(null);
        assertEquals(1, buffer.length());
        String result = buffer.get();
        assertNull(result);
        assertEquals(0, buffer.length());
        // internal first should have advanced
        // (no direct assertion needed – behaviour verified via length)
    }

    /**
     * Get does not affect other stored elements.
     */
    @Test
    void getDoesNotAffectOtherElements() throws Exception {
        setMaxSize(5);
        setFirst(0);
        setNumElems(3);
        setArrayElement(0, "eventM");
        setArrayElement(2, "eventN");
        setArrayElement(4, "eventO");
        String result = buffer.get();
        assertEquals("eventM", result);
        assertEquals(2, getNumElems());
        assertEquals(1, getFirst());
        // Verify untouched elements
        assertEquals("eventN", getArrayElement(2));
        assertEquals("eventO", getArrayElement(4));
    }

    /**
     * Null internal array should raise {@link NullPointerException}.
     */
    @Test
    void nullInternalArrayThrowsNullPointerException() throws Exception {
        setNumElems(1);
        // corrupt internal array
        setArray(null);
        assertThrows(NullPointerException.class, () -> buffer.get());
    }

    /**
     * {@code first} index out of bounds (equal to {@code maxSize}) should raise
     * {@link ArrayIndexOutOfBoundsException}.
     */
    @Test
    void firstIndexOutOfBoundsThrowsArrayIndexOutOfBoundsException() throws Exception {
        setMaxSize(5);
        // invalid index
        setFirst(5);
        setNumElems(1);
        // valid sized array
        setArray(new Object[5]);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> buffer.get());
    }

    /**
     * Zero {@code maxSize} with positive {@code numElems} should raise
     * {@link ArrayIndexOutOfBoundsException}.
     */
    @Test
    void zeroMaxSizeThrowsArrayIndexOutOfBoundsException() throws Exception {
        setMaxSize(0);
        setArray(new Object[0]);
        setNumElems(1);
        setFirst(0);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> buffer.get());
    }

    /**
     * Negative {@code first} index should raise {@link ArrayIndexOutOfBoundsException}.
     */
    @Test
    void negativeFirstIndexThrowsArrayIndexOutOfBoundsException() throws Exception {
        setMaxSize(5);
        setArray(new Object[5]);
        setFirst(-1);
        setNumElems(1);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> buffer.get());
    }

    @SuppressWarnings("unchecked")
    private void setArray(Object[] arr) throws Exception {
        setField("ea", arr);
    }

    @SuppressWarnings("unchecked")
    private Object[] getArray() throws Exception {
        return (Object[]) getField("ea");
    }
}
