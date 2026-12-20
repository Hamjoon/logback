package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.junit.jupiter.MockitoExtension;

// No Mockito usage here, but kept to match the template
@ExtendWith(MockitoExtension.class)
class CyclicBuffer_length_Test {

    private static final int BUFFER_CAPACITY = 3;

    private CyclicBuffer<String> buffer;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh buffer for each test to guarantee isolation.
        buffer = new CyclicBuffer<>(BUFFER_CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and avoid accidental reuse.
        buffer = null;
    }

    /**
     * Helper that asserts the current length of the buffer.
     */
    private void assertLength(int expected) {
        assertEquals(expected, buffer.length(), () -> "Expected length " + expected + " but was " + buffer.length());
    }

    @Test
    void length_isZeroImmediatelyAfterConstruction() {
        // JSON case: newly created buffer should have length 0
        assertLength(0);
    }

    @Test
    void length_increasesWhenAddingElements_upToCapacity() {
        buffer.add("a");
        assertLength(1);
        buffer.add("b");
        assertLength(2);
        buffer.add("c");
        assertLength(3);
        // Adding beyond capacity should keep length at maxSize.
        buffer.add("d");
        assertLength(3);
    }

    @Test
    void length_decreasesWhenGettingElements() {
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");
        assertLength(3);
        // get() removes the oldest element.
        assertEquals("first", buffer.get());
        assertLength(2);
        assertEquals("second", buffer.get());
        assertLength(1);
        assertEquals("third", buffer.get());
        assertLength(0);
    }

    @Test
    void length_isZeroAfterClear() {
        // JSON case: calling clear() empties the buffer; length() must return 0.
        buffer.add("a");
        buffer.add("b");
        assertLength(2);
        buffer.clear();
        assertLength(0);
    }

    @Test
    void length_reflectsResizeOperation() {
        // Fill to capacity first.
        buffer.add("one");
        buffer.add("two");
        buffer.add("three");
        assertLength(3);
        // Resize to a larger capacity – length should stay the same.
        buffer.resize(5);
        assertLength(3);
        // Add two more elements; length should now be 5 (the new max).
        buffer.add("four");
        buffer.add("five");
        assertLength(5);
        // Resize to a smaller capacity – length cannot exceed new maxSize.
        buffer.resize(2);
        assertLength(2);
    }

    @Test
    void length_ofClonedBufferMatchesOriginal() {
        buffer.add("zero");
        buffer.add("one");
        assertLength(2);
        CyclicBuffer<String> clone = new CyclicBuffer<>(buffer);
        assertEquals(buffer.length(), clone.length(), "Cloned buffer should report the same length as the original");
        // Mutating the original must not affect the clone's length.
        buffer.clear();
        assertLength(0);
        assertEquals(2, clone.length(), "Clone should retain its length after original is cleared");
    }

    @Test
    void length_isConsistentWithAsListSize() {
        buffer.add("alpha");
        buffer.add("beta");
        buffer.add("gamma");
        List<String> asList = buffer.asList();
        assertEquals(asList.size(), buffer.length(), "asList().size() should equal buffer.length()");
    }

    @Test
    void length_neverExceedsMaxSize() {
        for (int i = 0; i < 10; i++) {
            buffer.add("elem-" + i);
            assertTrue(buffer.length() <= BUFFER_CAPACITY, "Length should never be greater than maxSize");
        }
    }

    @Test
    void length_isOneAfterAddingSingleElement() {
        // JSON case: after adding a single element, length() must return 1.
        buffer.add("elem");
        assertLength(1);
    }

    @Test
    void length_equalsMaxSizeWhenBufferIsFull() {
        // JSON case: when the buffer is filled to its configured maximum size,
        // length() should equal maxSize.
        for (int i = 0; i < BUFFER_CAPACITY; i++) {
            buffer.add("e" + i);
        }
        assertLength(BUFFER_CAPACITY);
    }

    @Test
    void length_staysAtMaxSizeWhenAddingBeyondCapacity() {
        // JSON case: adding more elements than maxSize causes the buffer to wrap
        // around; length() must stay at maxSize (the buffer is full).
        for (int i = 0; i < BUFFER_CAPACITY + 2; i++) {
            buffer.add("e" + i);
        }
        assertLength(BUFFER_CAPACITY);
    }

    @Test
    void length_unchangedAfterResizeToLargerCapacity() {
        // JSON case: resizing to a larger capacity does not change the current
        // number of stored elements.
        buffer.add("x");
        buffer.add("y");
        // should be 2
        int beforeResize = buffer.length();
        buffer.resize(10);
        assertLength(beforeResize);
    }

    @Test
    void length_truncatedAfterResizeToSmallerCapacity() {
        // JSON case: resizing to a smaller size that is less than the current
        // number of elements truncates the excess elements; length() becomes the new size.
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");
        assertLength(3);
        // new maxSize = 2, should drop the oldest element
        buffer.resize(2);
        assertLength(2);
    }

    /**
     * Adds {@code count} elements to the buffer and checks that {@link CyclicBuffer#length()}
     * reports the expected value. The expected length is the minimum of {@code count}
     * and the buffer's {@code maxSize}, because the buffer wraps when it exceeds capacity.
     *
     * This test directly reflects the JSON test‑case group “CyclicBuffer.length() tests”.
     */
    @ParameterizedTest(name = "[{index}] add {0} elements → expected length {1}")
    @CsvSource({ // count, expectedLength
    // freshly created buffer
    "0, 0", // single element
    "1, 1", // fill to maxSize (BUFFER_CAPACITY = 3)
    "3, 3", // one element beyond capacity – length stays at maxSize
    "4, 3", // many elements – still capped at maxSize
    "5, 3" })
    void length_afterAddingElements(int count, int expectedLength) {
        for (int i = 0; i < count; i++) {
            buffer.add("elem-" + i);
        }
        assertLength(expectedLength);
    }
}
