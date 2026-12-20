package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class CyclicBuffer_get_Test {

    private static final int CAPACITY = 3;

    private CyclicBuffer<String> buffer;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a buffer with a known state for each test
        buffer = new CyclicBuffer<>(CAPACITY);
        buffer.add("a");
        buffer.add("b");
        // buffer is now full: [a, b, c]
        buffer.add("c");
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the buffer is cleared between tests
        buffer.clear();
    }

    private static Stream<Arguments> provideResizeCases() {
        return Stream.of(// oldest retained after shrink
        Arguments.of(0, "c"), // newest retained after shrink
        Arguments.of(2, "e"), // out‑of‑bounds after shrink
        Arguments.of(3, null));
    }

    @Test
    void getValidIndicesReturnsCorrectElements() {
        assertEquals("a", buffer.get(0), "Element at index 0 should be 'a'");
        assertEquals("b", buffer.get(1), "Element at index 1 should be 'b'");
        assertEquals("c", buffer.get(2), "Element at index 2 should be 'c'");
        // Verify that length is unchanged by get()
        assertEquals(CAPACITY, buffer.length(), "Length should remain unchanged after get()");
    }

    @Test
    void getNegativeIndexReturnsNull() {
        assertNull(buffer.get(-1), "Negative index should return null");
    }

    @Test
    void getIndexEqualToSizeReturnsNull() {
        assertNull(buffer.get(CAPACITY), "Index equal to size should return null");
    }

    @Test
    void getIndexGreaterThanSizeReturnsNull() {
        assertNull(buffer.get(CAPACITY + 5), "Index greater than size should return null");
    }

    @Test
    void getAfterWrapAroundReturnsCorrectElements() {
        // Adding a fourth element causes the oldest ('a') to be overwritten
        // buffer now logically contains [b, c, d]
        buffer.add("d");
        assertEquals("b", buffer.get(0), "After wrap, index 0 should be 'b'");
        assertEquals("c", buffer.get(1), "After wrap, index 1 should be 'c'");
        assertEquals("d", buffer.get(2), "After wrap, index 2 should be 'd'");
        // The original element 'a' should no longer be accessible
        assertNull(buffer.get(3), "Out‑of‑range index after wrap should still return null");
    }

    @Test
    void getFromEmptyBufferReturnsNull() {
        CyclicBuffer<String> empty = new CyclicBuffer<>(2);
        assertEquals(0, empty.length(), "New buffer should be empty");
        assertNull(empty.get(0), "Getting any index from an empty buffer should return null");
    }

    /**
     * After shrinking the buffer, only the newest elements should be retained.
     * The test is parameterised to verify several indices in the same logical
     * scenario.
     */
    @ParameterizedTest(name = "After resize, get({0}) should return {1}")
    @MethodSource("provideResizeCases")
    void getAfterResizeReturnsExpected(int i, String expected) {
        // --- arrange -------------------------------------------------------
        // start with a larger buffer (maxSize = 5) and fill it
        CyclicBuffer<String> bigBuffer = new CyclicBuffer<>(5);
        bigBuffer.add("a");
        bigBuffer.add("b");
        bigBuffer.add("c");
        bigBuffer.add("d");
        // buffer now holds [a,b,c,d,e] (full)
        bigBuffer.add("e");
        // shrink to size 3 – the three most recent elements (c,d,e) must stay
        bigBuffer.resize(3);
        // --- act -----------------------------------------------------------
        String actual = bigBuffer.get(i);
        // --- assert --------------------------------------------------------
        assertEquals(expected, actual, () -> String.format("After resizing to 3, get(%d) should be %s", i, expected == null ? "null" : "'" + expected + "'"));
    }

    /**
     * When the internal {@code maxSize} is set to {@code 0}, the modulo
     * operation in {@code get(int)} triggers a division‑by‑zero.
     * The test forces this situation via reflection.
     */
    @Test
    void getWithZeroMaxSizeThrowsArithmeticException() throws Exception {
        // --- arrange -------------------------------------------------------
        CyclicBuffer<String> zeroSizeBuffer = new CyclicBuffer<>(1);
        // ensure there is at least one element
        zeroSizeBuffer.add("x");
        // force maxSize = 0 using reflection
        Field maxSizeField = CyclicBuffer.class.getDeclaredField("maxSize");
        maxSizeField.setAccessible(true);
        maxSizeField.setInt(zeroSizeBuffer, 0);
        // also set the internal array to length 0 to avoid NPE before modulo
        Field eaField = CyclicBuffer.class.getDeclaredField("ea");
        eaField.setAccessible(true);
        eaField.set(zeroSizeBuffer, new Object[0]);
        // --- act & assert -------------------------------------------------
        assertThrows(ArithmeticException.class, () -> zeroSizeBuffer.get(0), "Getting an element when maxSize == 0 should throw ArithmeticException");
    }

    /**
     * If the internal storage array {@code ea} is {@code null},
     * any attempt to read from it must result in a {@link NullPointerException}.
     * This situation is simulated via reflection.
     */
    @Test
    void getWithNullInternalArrayThrowsNullPointerException() throws Exception {
        // --- arrange -------------------------------------------------------
        CyclicBuffer<String> nullArrayBuffer = new CyclicBuffer<>(1);
        // populate so that numElems > 0
        nullArrayBuffer.add("y");
        // set internal array to null
        Field eaField = CyclicBuffer.class.getDeclaredField("ea");
        eaField.setAccessible(true);
        eaField.set(nullArrayBuffer, null);
        // --- act & assert -------------------------------------------------
        assertThrows(NullPointerException.class, () -> nullArrayBuffer.get(0), "Accessing get() when internal array is null should throw NullPointerException");
    }
}
