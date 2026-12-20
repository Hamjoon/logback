package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class CyclicBuffer_get_Test {

    private CyclicBuffer<String> buffer;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a buffer with a capacity that is convenient for the tests.
        // Individual tests can replace this instance with a different size if needed.
        buffer = new CyclicBuffer<>(3);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the buffer to avoid accidental cross‑test contamination.
        if (buffer != null) {
            buffer.clear();
        }
    }

    /**
     * Verify that {@code get(int)} returns the correct element for
     * every valid index when the buffer is filled without wrapping.
     */
    @Test
    void getValidIndicesWithoutWrap() {
        buffer.add("zero");
        buffer.add("one");
        buffer.add("two");
        assertEquals(3, buffer.length(), "Buffer should contain three elements");
        assertEquals("zero", buffer.get(0), "Element at index 0 should be 'zero'");
        assertEquals("one", buffer.get(1), "Element at index 1 should be 'one'");
        assertEquals("two", buffer.get(2), "Element at index 2 should be 'two'");
    }

    /**
     * Verify that {@code get(int)} works correctly after the buffer has wrapped
     * around (i.e., when older elements are overwritten).
     */
    @Test
    void getValidIndicesAfterWrap() {
        // Use a small buffer to force wrapping.
        CyclicBuffer<String> small = new CyclicBuffer<>(2);
        small.add("first");
        small.add("second");
        // Adding a third element overwrites the oldest ("first").
        small.add("third");
        // The buffer now holds ["second", "third"] in that order.
        assertEquals(2, small.length(), "Buffer should contain two elements after wrap");
        assertEquals("second", small.get(0), "After wrap, index 0 should be the older retained element");
        assertEquals("third", small.get(1), "After wrap, index 1 should be the most recent element");
    }

    /**
     * Verify that out‑of‑range indices return {@code null} and do not throw.
     */
    @Test
    void getOutOfRangeReturnsNull() {
        buffer.add("only");
        assertEquals(1, buffer.length());
        assertNull(buffer.get(-1), "Negative index should return null");
        assertNull(buffer.get(1), "Index equal to size should return null");
        assertNull(buffer.get(42), "Large index should return null");
    }

    /**
     * Verify that calling {@code get(int)} on an empty buffer returns {@code null}.
     */
    @Test
    void getFromEmptyBufferReturnsNull() {
        assertEquals(0, buffer.length(), "Buffer should be empty");
        assertNull(buffer.get(0), "Getting any index from an empty buffer must return null");
    }

    /**
     * Ensure that {@code get(int)} does not modify the buffer size.
     */
    @Test
    void getDoesNotAlterLength() {
        buffer.add("a");
        buffer.add("b");
        int originalLength = buffer.length();
        buffer.get(0);
        buffer.get(1);
        // out‑of‑range, should be safe
        buffer.get(5);
        assertEquals(originalLength, buffer.length(), "Calling get must not change buffer length");
    }

    /**
     * Wrap‑around Retrieval: after adding six elements to a buffer of size 5,
     * the logical order becomes [B, C, D, E, A]. Index 1 should return "C".
     */
    @Test
    void wrapAroundRetrieval_index1_returnsC() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        // Add A, B, C, D, E, A (the sixth element overwrites the first A)
        cb.add("A");
        cb.add("B");
        cb.add("C");
        cb.add("D");
        cb.add("E");
        // overwrites the original "A"
        cb.add("A");
        // Expected logical order: B, C, D, E, A
        assertEquals(5, cb.length(), "Buffer should be full (5 elements)");
        assertEquals("C", cb.get(1), "Index 1 should map to element 'C' after wrap‑around");
    }

    /**
     * Wrap‑around Retrieval: same state as above, index 4 should return "A".
     */
    @Test
    void wrapAroundRetrieval_index4_returnsA() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("A");
        cb.add("B");
        cb.add("C");
        cb.add("D");
        cb.add("E");
        // overwrite oldest
        cb.add("A");
        assertEquals("A", cb.get(4), "Index 4 should map to the newest element 'A' after wrap‑around");
    }

    /**
     * Normal Retrieval Within Bounds: buffer capacity 5, add A, B, C.
     * Verify get(0) -> A and get(2) -> C.
     */
    @Test
    void normalRetrievalWithinBounds() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("A");
        cb.add("B");
        cb.add("C");
        assertEquals(3, cb.length(), "Buffer should contain three elements");
        assertEquals("A", cb.get(0), "Index 0 should return 'A'");
        assertEquals("C", cb.get(2), "Index 2 should return 'C'");
    }

    /**
     * Full Buffer No Wrap Retrieval: fill buffer exactly to its maxSize (5)
     * and verify the last element.
     */
    @Test
    void fullBufferNoWrapRetrieval() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("A");
        cb.add("B");
        cb.add("C");
        cb.add("D");
        cb.add("E");
        assertEquals(5, cb.length(), "Buffer should be full");
        assertEquals("E", cb.get(4), "Index 4 should return the last element 'E'");
    }

    /**
     * After Clear Retrieval: fill the buffer, clear it, then verify that
     * any get returns null.
     */
    @Test
    void afterClearRetrieval() {
        buffer.add("X");
        buffer.add("Y");
        buffer.clear();
        assertEquals(0, buffer.length(), "Buffer should be empty after clear");
        assertNull(buffer.get(0), "Getting any index after clear must return null");
    }

    /**
     * After Resize Smaller Retrieval: start with A‑D in a size‑5 buffer,
     * resize to 3 (keeping most recent 3 elements B, C, D) and verify get(1) -> C.
     */
    @Test
    void afterResizeSmallerRetrieval() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("A");
        cb.add("B");
        cb.add("C");
        cb.add("D");
        // Resize to a smaller capacity (3). Expected to keep B, C, D.
        cb.resize(3);
        assertEquals(3, cb.length(), "After resize, buffer should contain three elements");
        assertEquals("C", cb.get(1), "Index 1 should return 'C' after resizing down");
    }

    /**
     * Null Element Retrieval: explicitly add a null element and verify that
     * get returns null for that position (distinguish from out‑of‑bounds null).
     */
    @Test
    void nullElementRetrieval() {
        buffer.add(null);
        buffer.add("notNull");
        assertEquals(2, buffer.length(), "Buffer should contain two elements");
        assertNull(buffer.get(0), "Stored null element should be returned as null");
        assertEquals("notNull", buffer.get(1), "Second element should be 'notNull'");
    }

    /**
     * Zero MaxSize Exception: resizing the buffer to size 0 causes a division‑by‑zero
     * when {@code get} performs the modulo operation.
     */
    @Test
    void zeroMaxSizeException() {
        // Resize to zero – the internal array will be empty.
        buffer.resize(0);
        // The buffer now has maxSize = 0; any call to get should throw ArithmeticException.
        assertThrows(ArithmeticException.class, () -> buffer.get(0), "Calling get on a buffer with maxSize 0 must throw ArithmeticException");
    }

    /**
     * Null Internal Array Exception: force the internal array {@code ea} to null
     * via reflection while {@code numElems} > 0, then verify that {@code get}
     * throws a NullPointerException.
     */
    @Test
    void nullInternalArrayException() throws Exception {
        buffer.add("elem");
        // Use reflection to set the private field 'ea' to null.
        Field eaField = CyclicBuffer.class.getDeclaredField("ea");
        eaField.setAccessible(true);
        eaField.set(buffer, null);
        assertThrows(NullPointerException.class, () -> buffer.get(0), "Accessing get when internal array is null should throw NullPointerException");
    }

    /**
     * Negative First Index Exception: set {@code first} to a negative value via
     * reflection and verify that {@code get} throws ArrayIndexOutOfBoundsException.
     */
    @Test
    void negativeFirstIndexException() throws Exception {
        buffer.add("elem");
        // Manipulate private field 'first' to -1.
        Field firstField = CyclicBuffer.class.getDeclaredField("first");
        firstField.setAccessible(true);
        firstField.setInt(buffer, -1);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> buffer.get(0), "Negative 'first' should cause ArrayIndexOutOfBoundsException");
    }

    /**
     * Negative MaxSize Exception: set {@code maxSize} to a negative number via
     * reflection while the buffer contains elements, then verify that {@code get}
     * throws ArrayIndexOutOfBoundsException.
     */
    @Test
    void negativeMaxSizeException() throws Exception {
        buffer.add("elem1");
        buffer.add("elem2");
        // Set maxSize to -5.
        Field maxSizeField = CyclicBuffer.class.getDeclaredField("maxSize");
        maxSizeField.setAccessible(true);
        maxSizeField.setInt(buffer, -5);
        // The modulo operation with a negative divisor yields a negative remainder,
        // leading to an illegal array index.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> buffer.get(0), "Negative maxSize should cause ArrayIndexOutOfBoundsException");
    }

    /**
     * Parameterised test for the wrap‑around scenario covering both index 1 and 4.
     * Demonstrates use of @ParameterizedTest and @CsvSource.
     */
    @ParameterizedTest(name = "wrapAround index={0} should return {1}")
    @CsvSource({ "1, C", "4, A" })
    void wrapAroundParameterized(int index, String expected) {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("A");
        cb.add("B");
        cb.add("C");
        cb.add("D");
        cb.add("E");
        // overwrite oldest
        cb.add("A");
        assertEquals(expected, cb.get(index), "Index " + index + " should map to element '" + expected + "' after wrap‑around");
    }
}
