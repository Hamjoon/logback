package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.List;

class CyclicBuffer_get_Test {

    private CyclicBuffer<String> buffer;

    @BeforeEach
    void setupBeforeEach() {
        // Use a buffer size that allows us to test wrap‑around behaviour easily
        buffer = new CyclicBuffer<>(3);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release reference – not strictly required but keeps the pattern clear
        buffer = null;
    }

    /**
     * Helper to set a private field via reflection.
     */
    private static void setPrivateField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (Exception e) {
            throw new RuntimeException("Failed to set field '" + fieldName + "'", e);
        }
    }

    @Test
    @DisplayName("get(int) returns correct element for valid indices")
    void getReturnsCorrectElement() {
        buffer.add("zero");
        buffer.add("one");
        buffer.add("two");
        assertEquals("zero", buffer.get(0));
        assertEquals("one", buffer.get(1));
        assertEquals("two", buffer.get(2));
    }

    @Test
    @DisplayName("get(int) returns null for negative index")
    void getNegativeIndexReturnsNull() {
        buffer.add("only");
        assertNull(buffer.get(-1), "Negative index should return null");
    }

    @Test
    @DisplayName("get(int) returns null for index >= number of stored elements")
    void getIndexTooLargeReturnsNull() {
        buffer.add("first");
        buffer.add("second");
        // buffer currently holds 2 elements (indices 0 and 1)
        assertNull(buffer.get(2), "Index equal to size should return null");
        assertNull(buffer.get(3), "Index greater than size should return null");
    }

    @Test
    @DisplayName("get(int) works correctly after buffer wraps around")
    void getAfterWrapAround() {
        // Fill buffer to capacity
        // index 0
        buffer.add("A");
        // index 1
        buffer.add("B");
        // index 2 (full)
        buffer.add("C");
        // Adding another element causes the oldest ("A") to be overwritten
        // now buffer contains B, C, D
        buffer.add("D");
        // Verify internal ordering via get(i)
        assertEquals("B", buffer.get(0));
        assertEquals("C", buffer.get(1));
        assertEquals("D", buffer.get(2));
        // Add two more elements to cause another wrap
        // now contains C, D, E
        buffer.add("E");
        // now contains D, E, F
        buffer.add("F");
        assertEquals("D", buffer.get(0));
        assertEquals("E", buffer.get(1));
        assertEquals("F", buffer.get(2));
    }

    @Test
    @DisplayName("get(int) returns null after buffer is cleared")
    void getAfterClearReturnsNull() {
        buffer.add("x");
        buffer.add("y");
        buffer.clear();
        assertEquals(0, buffer.length(), "Buffer should be empty after clear");
        assertNull(buffer.get(0));
        assertNull(buffer.get(1));
    }

    @Test
    @DisplayName("get(int) on an empty buffer returns null")
    void getEmptyBuffer() {
        // No elements have been added; numElems == 0
        assertNull(buffer.get(0), "Calling get(0) on a newly created buffer should return null");
    }

    @Test
    @DisplayName("get(int) throws NullPointerException when internal array is null")
    void testGetNullArray() {
        // Populate the buffer so that numElems > 0
        buffer.add("elem");
        // Force the internal storage array to null via reflection
        setPrivateField(buffer, "ea", null);
        // The bounds check passes (i == 0, numElems == 1) and the modulo
        // operation is evaluated, after which the null array is accessed.
        assertThrows(NullPointerException.class, () -> buffer.get(0), "When internal array 'ea' is null, get(0) should throw NullPointerException");
    }

    @Test
    @DisplayName("get(int) throws ArithmeticException when maxSize is zero")
    void testGetZeroMaxSize() {
        // Set maxSize to 0 and numElems to 1 so the range check succeeds.
        setPrivateField(buffer, "maxSize", 0);
        setPrivateField(buffer, "numElems", 1);
        // Provide a non‑null array to avoid NPE before the modulo operation.
        setPrivateField(buffer, "ea", new String[0]);
        // The modulo operation (first + i) % maxSize triggers division by zero.
        assertThrows(ArithmeticException.class, () -> buffer.get(0), "When maxSize is zero, get(0) should throw ArithmeticException due to division by zero");
    }

    @Test
    @DisplayName("get(int) throws ArrayIndexOutOfBoundsException when first is negative")
    void testGetNegativeFirst() {
        // Prepare a non‑null internal array.
        String[] internal = new String[3];
        internal[0] = "a";
        internal[1] = "b";
        internal[2] = "c";
        setPrivateField(buffer, "ea", internal);
        setPrivateField(buffer, "maxSize", 3);
        // illegal negative start index
        setPrivateField(buffer, "first", -1);
        // make the range check pass
        setPrivateField(buffer, "numElems", 1);
        // (first + i) % maxSize yields -1, causing an out‑of‑bounds access.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> buffer.get(0), "When 'first' is negative, get(0) should throw ArrayIndexOutOfBoundsException");
    }
}
