package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

// kept to match the provided template
@ExtendWith(MockitoExtension.class)
class CyclicBuffer_get_2_Test {

    private CyclicBuffer<String> buffer;

    @BeforeEach
    void setupBeforeEach() {
        // Use a small size to make wrap‑around easy to reason about.
        buffer = new CyclicBuffer<>(3);
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the buffer to avoid accidental state leakage
        // between tests (even though a new instance is created for each test).
        buffer.clear();
        buffer = null;
    }

    private static Stream<Arguments> sequentialGetProvider() {
        return Stream.of(// three elements, three successive gets
        Arguments.of("three sequential gets", List.of("a", "b", "c"), List.of("a", "b", "c")), // single element, single get
        Arguments.of("single element get", List.of("X"), List.of("X")));
    }

    @Test
    void getFromEmptyBufferReturnsNullAndLeavesSizeZero() {
        assertEquals(0, buffer.length(), "Buffer should start empty");
        assertNull(buffer.get(), "Calling get() on an empty buffer must return null");
        assertEquals(0, buffer.length(), "Size must remain zero after get() on empty buffer");
    }

    @Test
    void getDecrementsSizeAndReturnsFirstInsertedElement() {
        buffer.add("first");
        buffer.add("second");
        assertEquals(2, buffer.length());
        String retrieved = buffer.get();
        assertEquals("first", retrieved, "get() should return the oldest element");
        assertEquals(1, buffer.length(), "Size must be decremented after a successful get()");
    }

    @Test
    void getHandlesWrapAroundCorrectly() {
        // Fill the buffer completely.
        // index 0
        buffer.add("A");
        // index 1
        buffer.add("B");
        // index 2 (last position)
        buffer.add("C");
        assertEquals(3, buffer.length());
        // Remove one element – this will move 'first' forward.
        assertEquals("A", buffer.get());
        assertEquals(2, buffer.length());
        // Add another element – this should wrap 'last' back to index 0.
        buffer.add("D");
        assertEquals(3, buffer.length());
        // The logical order now is: B, C, D
        List<String> expected = List.of("B", "C", "D");
        assertEquals(expected, buffer.asList(), "Buffer contents must reflect wrap‑around ordering");
        // Pull elements one by one to ensure get() respects the new order.
        assertEquals("B", buffer.get());
        assertEquals("C", buffer.get());
        assertEquals("D", buffer.get());
        assertEquals(0, buffer.length(), "All elements should have been removed");
    }

    @Test
    void successiveGetsReturnNullWhenBufferBecomesEmpty() {
        buffer.add("only");
        assertEquals(1, buffer.length());
        assertEquals("only", buffer.get());
        assertEquals(0, buffer.length());
        // Subsequent calls should keep returning null.
        assertNull(buffer.get());
        assertNull(buffer.get());
        assertEquals(0, buffer.length(), "Size must stay at zero after repeated get() on empty buffer");
    }

    @ParameterizedTest(name = "{index}: get() returns {0}")
    @MethodSource("sequentialGetProvider")
    void sequentialGetsReturnExpected(String description, List<String> initialElements, List<String> expectedGets) {
        // Populate the buffer with the supplied initial elements.
        initialElements.forEach(buffer::add);
        assertEquals(initialElements.size(), buffer.length(), "Pre‑condition: buffer size must match number of inserted elements");
        // Perform the gets and compare with the expected sequence.
        for (String expected : expectedGets) {
            assertEquals(expected, buffer.get(), () -> "Unexpected element returned during " + description);
        }
        // After consuming all expected elements, the buffer should be empty.
        assertEquals(0, buffer.length(), () -> "Buffer should be empty after " + description);
    }

    @Test
    void getThrowsNullPointerExceptionWhenInternalArrayIsNull() throws Exception {
        // Arrange: put a dummy element so that numElems > 0
        buffer.add("dummy");
        assertEquals(1, buffer.length());
        // Use reflection to set the internal array `ea` to null.
        Field eaField = CyclicBuffer.class.getDeclaredField("ea");
        eaField.setAccessible(true);
        eaField.set(buffer, null);
        // Act & Assert: NPE is expected because the method dereferences `ea[first]`.
        assertThrows(NullPointerException.class, buffer::get, "When internal storage array is null, get() should throw NullPointerException");
    }

    @Test
    void getThrowsArrayIndexOutOfBoundsExceptionWhenFirstIndexExceedsArrayLength() throws Exception {
        // Arrange: fill the buffer with one element so that numElems > 0
        buffer.add("elem");
        assertEquals(1, buffer.length());
        // Use reflection to set `first` equal to `maxSize` (which is out of bounds).
        Field firstField = CyclicBuffer.class.getDeclaredField("first");
        firstField.setAccessible(true);
        // e.g., 3
        firstField.setInt(buffer, buffer.getMaxSize());
        // Act & Assert: accessing ea[first] should now throw AIOOBE.
        assertThrows(ArrayIndexOutOfBoundsException.class, buffer::get, "When `first` points outside the internal array, get() should throw ArrayIndexOutOfBoundsException");
    }

    @Test
    void asListReflectsRemovedElements() {
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");
        assertEquals(3, buffer.length());
        // Remove the oldest element.
        assertEquals("a", buffer.get());
        assertEquals(2, buffer.length());
        // The remaining elements should be "b" and "c".
        List<String> expected = List.of("b", "c");
        assertEquals(expected, buffer.asList(), "asList() must return only the elements that are still present after a get()");
    }

    @Test
    void wrapAroundBehaviorVerifiedWithAddAfterEmptying() {
        // Fill the buffer completely.
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");
        assertEquals(3, buffer.length());
        // Remove all three elements.
        assertEquals("first", buffer.get());
        assertEquals("second", buffer.get());
        assertEquals("third", buffer.get());
        // Buffer is now empty and `first` should have wrapped to 0.
        assertEquals(0, buffer.length());
        // Add a new element and retrieve it.
        buffer.add("fourth");
        assertEquals("fourth", buffer.get(), "After wrap‑around, a newly added element must be retrievable");
    }
}