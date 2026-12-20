package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link CyclicBuffer#get(int)} and related behaviour.
 *
 * The original test file mistakenly re‑implemented parts of {@code CyclicBuffer}
 * inside the test class, causing compilation errors (duplicate imports,
 * undefined generic type {@code E}, etc.).  This version removes the duplicated
 * implementation and exercises the real {@code CyclicBuffer} class directly.
 */
@ExtendWith(MockitoExtension.class)
class CyclicBuffer_get_Test {

    private CyclicBuffer<String> buffer;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a buffer with a convenient capacity for the tests.
        buffer = new CyclicBuffer<>(3);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the buffer to avoid cross‑test contamination.
        if (buffer != null) {
            buffer.clear();
        }
    }

    /* --------------------------------------------------------------------- */
    /*                     Tests for normal operation                        */
    /* --------------------------------------------------------------------- */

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

    @Test
    void getValidIndicesAfterWrap() {
        CyclicBuffer<String> small = new CyclicBuffer<>(2);
        small.add("first");
        small.add("second");
        // Adding a third element overwrites the oldest ("first").
        small.add("third");
        assertEquals(2, small.length(), "Buffer should contain two elements after wrap");
        assertEquals("second", small.get(0), "After wrap, index 0 should be the older retained element");
        assertEquals("third", small.get(1), "After wrap, index 1 should be the most recent element");
    }

    @Test
    void getOutOfRangeReturnsNull() {
        buffer.add("only");
        assertEquals(1, buffer.length());
        assertNull(buffer.get(-1), "Negative index should return null");
        assertNull(buffer.get(1), "Index equal to size should return null");
        assertNull(buffer.get(42), "Large index should return null");
    }

    @Test
    void getFromEmptyBufferReturnsNull() {
        assertEquals(0, buffer.length(), "Buffer should be empty");
        assertNull(buffer.get(0), "Getting any index from an empty buffer must return null");
    }

    @Test
    void getDoesNotAlterLength() {
        buffer.add("a");
        buffer.add("b");
        int originalLength = buffer.length();
        buffer.get(0);
        buffer.get(1);
        buffer.get(5); // out‑of‑range, should be safe
        assertEquals(originalLength, buffer.length(), "Calling get must not change buffer length");
    }

    @Test
    void wrapAroundRetrieval_index1_returnsC() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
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

    @Test
    void afterClearRetrieval() {
        buffer.add("X");
        buffer.add("Y");
        buffer.clear();
        assertEquals(0, buffer.length(), "Buffer should be empty after clear");
        assertNull(buffer.get(0), "Getting any index after clear must return null");
    }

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

    @Test
    void nullElementRetrieval() {
        buffer.add(null);
        buffer.add("notNull");
        assertEquals(2, buffer.length(), "Buffer should contain two elements");
        assertNull(buffer.get(0), "Stored null element should be returned as null");
        assertEquals("notNull", buffer.get(1), "Second element should be 'notNull'");
    }

    @Test
    void zeroMaxSizeException() {
        // Resize to zero – the internal array will be empty.
        buffer.resize(0);
        // Any call to get should now throw ArithmeticException (division by zero in modulo).
        assertThrows(ArithmeticException.class, () -> buffer.get(0),
                "Calling get on a buffer with maxSize 0 must throw ArithmeticException");
    }

    @Test
    void nullInternalArrayException() throws Exception {
        buffer.add("elem");
        // Use reflection to set the private field 'ea' to null.
        Field eaField = CyclicBuffer.class.getDeclaredField("ea");
        eaField.setAccessible(true);
        eaField.set(buffer, null);
        assertThrows(NullPointerException.class, () -> buffer.get(0),
                "Accessing get when internal array is null should throw NullPointerException");
    }

    @Test
    void negativeFirstIndexException() throws Exception {
        buffer.add("elem");
        // Manipulate private field 'first' to -1.
        Field firstField = CyclicBuffer.class.getDeclaredField("first");
        firstField.setAccessible(true);
        firstField.setInt(buffer, -1);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> buffer.get(0),
                "Negative 'first' should cause ArrayIndexOutOfBoundsException");
    }

    @Test
    void negativeMaxSizeException() throws Exception {
        buffer.add("elem1");
        buffer.add("elem2");
        // Set maxSize to -5 via reflection.
        Field maxSizeField = CyclicBuffer.class.getDeclaredField("maxSize");
        maxSizeField.setAccessible(true);
        maxSizeField.setInt(buffer, -5);
        // The modulo operation with a negative divisor leads to an illegal index.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> buffer.get(0),
                "Negative maxSize should cause ArrayIndexOutOfBoundsException");
    }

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
        assertEquals(expected, cb.get(index),
                "Index " + index + " should map to element '" + expected + "' after wrap‑around");
    }
}