package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class CyclicBuffer_clear_Test {

    private CyclicBuffer<String> buffer;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh buffer for each test case.
        buffer = new CyclicBuffer<>(5);
    }

    @AfterEach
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
    private void setMaxSizeViaReflection(CyclicBuffer<?> buf, int newSize) throws Exception {
        Field maxSizeField = CyclicBuffer.class.getDeclaredField("maxSize");
        maxSizeField.setAccessible(true);
        maxSizeField.setInt(buf, newSize);
    }

    /**
     * Verify that {@code clear()} empties a populated buffer.
     */
    @Test
    void clearEmptiesBuffer() {
        // Populate the buffer up to its capacity.
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");
        buffer.add("d");
        buffer.add("e");
        assertEquals(5, buffer.length(), "Pre‑condition: buffer should be full");
        // Perform the clear operation.
        buffer.clear();
        // Buffer must be empty afterwards.
        assertEquals(0, buffer.length(), "Buffer length after clear should be 0");
        assertEquals(Collections.emptyList(), buffer.asList(), "asList() should return an empty list after clear");
    }

    /**
     * Verify that calling {@code clear()} on an already empty buffer is a no‑op.
     */
    @Test
    void clearOnEmptyBuffer() {
        assertEquals(0, buffer.length(), "Buffer should start empty");
        // should not throw or change state
        buffer.clear();
        assertEquals(0, buffer.length(), "Buffer should remain empty after clear");
        assertEquals(Collections.emptyList(), buffer.asList(), "asList() should still be empty");
    }

    /**
     * Verify that the buffer can be reused after a clear.
     */
    @Test
    void reuseAfterClear() {
        buffer.add("first");
        buffer.add("second");
        assertEquals(2, buffer.length());
        buffer.clear();
        assertEquals(0, buffer.length());
        // Add new elements after clearing.
        buffer.add("new1");
        buffer.add("new2");
        buffer.add("new3");
        assertEquals(3, buffer.length());
        // Verify order of retrieval.
        assertEquals("new1", buffer.get());
        assertEquals("new2", buffer.get());
        assertEquals("new3", buffer.get());
        assertEquals(0, buffer.length(), "All elements should have been consumed");
    }

    /**
     * Verify that clearing a buffer does not affect a clone created before the clear.
     */
    @Test
    void clearDoesNotAffectClone() {
        buffer.add("zero");
        buffer.add("one");
        assertEquals(2, buffer.length());
        // Clone the buffer before clearing the original.
        CyclicBuffer<String> clone = new CyclicBuffer<>(buffer);
        assertEquals(2, clone.length());
        // Clear the original buffer.
        buffer.clear();
        assertEquals(0, buffer.length());
        // The clone should retain its original contents.
        List<String> expected = List.of("zero", "one");
        assertEquals(expected, clone.asList(), "Clone should retain its elements after original is cleared");
        assertEquals(2, clone.length(), "Clone length should remain unchanged");
    }

    /**
     * Verify that {@code clear()} throws an exception when the internal {@code maxSize}
     * is negative or zero. The underlying {@code init(int)} method is expected to reject
     * such values and throw {@link IllegalArgumentException} (or {@link NegativeArraySizeException}
     * in some implementations). The test uses reflection to inject the illegal size.
     *
     * @param illegalSize the invalid maxSize value (-1 or 0)
     */
    @ParameterizedTest(name = "clear() with illegal maxSize = {0}")
    @ValueSource(ints = { -1, 0 })
    void clearWithIllegalMaxSize_throwsException(int illegalSize) throws Exception {
        // Arrange: inject an illegal maxSize directly.
        setMaxSizeViaReflection(buffer, illegalSize);
        // Act & Assert: clear() should propagate the exception thrown by init().
        Exception thrown = assertThrows(Exception.class, buffer::clear, "clear() should throw when maxSize is " + illegalSize);
        // The exact exception type may vary between IllegalArgumentException and
        // NegativeArraySizeException; both indicate an invalid capacity.
        assertTrue(thrown instanceof IllegalArgumentException || thrown instanceof NegativeArraySizeException, "Expected IllegalArgumentException or NegativeArraySizeException, but got: " + thrown.getClass().getName());
    }
}
