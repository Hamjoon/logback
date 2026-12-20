package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.function.Executable;
import java.lang.reflect.Field;

class CyclicBuffer_resize_Test {

    private CyclicBuffer<String> buffer;

    @BeforeEach
    void setupBeforeEach() {
        // Start each test with a fresh buffer of size 5 (arbitrary non‑edge size).
        buffer = new CyclicBuffer<>(5);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent.
        buffer = null;
    }

    /**
     * Retrieves the value of a private {@code int} field from the given object.
     *
     * @param target    the object containing the field
     * @param fieldName the name of the field
     * @return the int value stored in the field
     * @throws Exception if reflection fails
     */
    private static int getPrivateIntField(Object target, String fieldName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        return f.getInt(target);
    }

    /**
     * Sets the value of a private field (any type) on the given object.
     *
     * @param target    the object whose field should be modified
     * @param fieldName the name of the field
     * @param value     the new value to assign
     * @throws Exception if reflection fails
     */
    private static void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    void resizeLargerKeepsElementsAndUpdatesMaxSize() {
        // given
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");
        assertEquals(3, buffer.length());
        assertEquals(5, buffer.getMaxSize());
        // when
        buffer.resize(8);
        // then
        assertEquals(8, buffer.getMaxSize(), "maxSize should be updated to the new size");
        assertEquals(3, buffer.length(), "number of stored elements must stay the same");
        List<String> expected = Arrays.asList("a", "b", "c");
        assertEquals(expected, buffer.asList(), "elements must retain their order after enlarging");
    }

    @Test
    void resizeSmallerTruncatesExcessElements() {
        // given
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");
        buffer.add("d");
        // buffer is now full (size 5)
        buffer.add("e");
        assertEquals(5, buffer.length());
        // when
        buffer.resize(3);
        // then
        assertEquals(3, buffer.getMaxSize(), "maxSize should shrink to the new size");
        assertEquals(3, buffer.length(), "only the first three elements should remain");
        List<String> expected = Arrays.asList("a", "b", "c");
        assertEquals(expected, buffer.asList(), "remaining elements must be the earliest inserted ones");
    }

    @Test
    void resizeToSameSizeIsNoOp() {
        // given
        buffer.add("x");
        buffer.add("y");
        int originalMax = buffer.getMaxSize();
        int originalLength = buffer.length();
        List<String> originalList = buffer.asList();
        // when
        buffer.resize(originalMax);
        // then
        assertEquals(originalMax, buffer.getMaxSize(), "maxSize must stay unchanged");
        assertEquals(originalLength, buffer.length(), "length must stay unchanged");
        assertEquals(originalList, buffer.asList(), "contents must stay unchanged");
    }

    @Test
    void resizeNegativeThrowsIllegalArgumentException() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> buffer.resize(-1), "Resizing to a negative size should throw IllegalArgumentException");
        assertTrue(thrown.getMessage().contains("Negative array size"));
    }

    /**
     * The method should return immediately when {@code newSize == numElems}.
     * This test verifies that all internal state (first, last, maxSize,
     * numElems and the element order) stays unchanged.
     */
    @Test
    void resizeNoOpWhenNewSizeEqualsNumElems() throws Exception {
        // Fill the buffer with three elements (numElems = 3, maxSize = 5)
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");
        // Capture internal state before the resize call
        int originalFirst = getPrivateIntField(buffer, "first");
        int originalLast = getPrivateIntField(buffer, "last");
        // public getter
        int originalMaxSize = buffer.getMaxSize();
        int originalNumElems = getPrivateIntField(buffer, "numElems");
        List<String> originalContent = buffer.asList();
        // Resize to exactly the current number of elements
        buffer.resize(originalNumElems);
        // Verify that nothing changed
        assertEquals(originalMaxSize, buffer.getMaxSize(), "maxSize must remain unchanged");
        assertEquals(originalNumElems, buffer.length(), "length must remain unchanged");
        assertEquals(originalFirst, getPrivateIntField(buffer, "first"), "first index must remain unchanged");
        assertEquals(originalLast, getPrivateIntField(buffer, "last"), "last index must remain unchanged");
        assertEquals(originalContent, buffer.asList(), "buffer content order must remain unchanged");
    }

    /**
     * If the internal array {@code ea} is {@code null}, any attempt to resize
     * should result in a {@link NullPointerException}. The test forces the
     * internal field to {@code null} via reflection.
     */
    @Test
    void resizeWhenInternalArrayIsNullThrowsNPE() throws Exception {
        // Use reflection to set the private field 'ea' to null
        setPrivateField(buffer, "ea", null);
        // The resize operation should now throw NPE
        Executable resizeCall = () -> buffer.resize(5);
        NullPointerException npe = assertThrows(NullPointerException.class, resizeCall, "Resizing when internal array is null should throw NullPointerException");
        // Optionally check the message – implementation may not provide one
        assertNull(npe.getMessage(), "NPE message is expected to be null or implementation‑specific");
    }
}
