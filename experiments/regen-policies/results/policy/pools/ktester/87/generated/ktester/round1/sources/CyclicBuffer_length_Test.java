package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class CyclicBuffer_length_Test {

    /**
     * Buffer used in most tests.
     */
    private CyclicBuffer<String> buffer;

    /**
     * A second buffer used for cloning related tests.
     */
    private CyclicBuffer<String> otherBuffer;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh buffer of size 3 before each test.
        buffer = new CyclicBuffer<>(3);
        otherBuffer = new CyclicBuffer<>(3);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the test tidy.
        buffer = null;
        otherBuffer = null;
    }

    /**
     * Helper that asserts the length reported by the buffer.
     */
    private void assertLength(CyclicBuffer<String> cb, int expected) {
        assertEquals(expected, cb.length(), "Expected length " + expected + " but got " + cb.length());
    }

    @Test
    void initialLengthIsZero() {
        // A newly created buffer must report length 0.
        assertLength(buffer, 0);
    }

    @Test
    void lengthReflectsNumberOfAddedElements() {
        // Verify length after each add, including the wrap‑around case.
        assertLength(buffer, 0);
        buffer.add("first");
        assertLength(buffer, 1);
        buffer.add("second");
        assertLength(buffer, 2);
        buffer.add("third");
        assertLength(buffer, 3);
        // Adding beyond maxSize overwrites the oldest element, length stays maxSize.
        buffer.add("fourth");
        assertLength(buffer, 3);
    }

    @Test
    void lengthDecreasesWhenElementsAreRemovedViaGet() {
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");
        assertLength(buffer, 3);
        // get() removes the oldest element ("a")
        assertEquals("a", buffer.get());
        assertLength(buffer, 2);
        // get() removes the next oldest element ("b")
        assertEquals("b", buffer.get());
        assertLength(buffer, 1);
        // final element
        assertEquals("c", buffer.get());
        assertLength(buffer, 0);
    }

    @Test
    void lengthIsZeroAfterClear() {
        buffer.add("x");
        buffer.add("y");
        assertLength(buffer, 2);
        buffer.clear();
        assertLength(buffer, 0);
    }

    @Test
    void lengthAfterResizeLargerKeepsCurrentElements() {
        buffer.add("one");
        buffer.add("two");
        assertLength(buffer, 2);
        // Resize to a larger capacity – length should stay the same.
        buffer.resize(5);
        assertLength(buffer, 2);
        // Adding more elements up to the new capacity.
        buffer.add("three");
        buffer.add("four");
        buffer.add("five");
        assertLength(buffer, 5);
    }

    @Test
    void lengthAfterResizeSmallerTruncatesIfNecessary() {
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");
        assertLength(buffer, 3);
        // Resize to a smaller capacity (2). The buffer should drop the oldest element.
        buffer.resize(2);
        assertLength(buffer, 2);
        // The remaining elements should be the most recent ones.
        List<String> expected = Arrays.asList("b", "c");
        assertEquals(expected, buffer.asList());
    }

    @Test
    void lengthOnClonedBufferMatchesOriginal() {
        buffer.add("zero");
        buffer.add("one");
        assertLength(buffer, 2);
        CyclicBuffer<String> clone = new CyclicBuffer<>(buffer);
        assertLength(clone, 2);
        // Modifying the original should not affect the clone.
        buffer.clear();
        assertLength(buffer, 0);
        assertLength(clone, 2);
        List<String> witness = Arrays.asList("zero", "one");
        assertEquals(witness, clone.asList());
    }

    @Test
    void constructorRejectsNonPositiveSize() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> new CyclicBuffer<String>(0));
        assertTrue(thrown.getMessage().contains("positive integer"));
    }

    /**
     * Parameterized test that adds {@code n} elements (where {@code n} ≤ maxSize)
     * and checks that {@code length()} equals {@code n}.
     *
     * <p>This reduces duplication compared to writing a separate test for each
     * count.
     */
    @ParameterizedTest
    @ValueSource(ints = { 1, 2, 3 })
    void lengthMatchesNumberOfAddsWhenWithinCapacity(int count) {
        for (int i = 0; i < count; i++) {
            buffer.add("e" + i);
        }
        assertLength(buffer, count);
    }

    /**
     * Parameterized test that adds more elements than the buffer capacity
     * and verifies that {@code length()} never exceeds {@code maxSize}.
     */
    @ParameterizedTest
    @ValueSource(ints = { 4, 5, 10 })
    void lengthNeverExceedsMaxSizeWhenOverfilled(int totalAdds) {
        for (int i = 0; i < totalAdds; i++) {
            buffer.add("elem-" + i);
        }
        // The buffer was created with maxSize 3.
        assertLength(buffer, 3);
    }

    /**
     * Uses reflection to ensure that the public {@code length()} method is
     * consistent with the private {@code numElems} field after a series of
     * operations. This guards against accidental divergence if the internal
     * implementation changes.
     */
    @Test
    void lengthConsistentWithInternalNumElemsField() throws Exception {
        // Populate the buffer partially.
        buffer.add("a");
        buffer.add("b");
        // Access the private field.
        Field numElemsField = CyclicBuffer.class.getDeclaredField("numElems");
        numElemsField.setAccessible(true);
        int internal = (int) numElemsField.get(buffer);
        assertEquals(internal, buffer.length(), "Public length() should match private numElems field");
        // Remove one element via get().
        buffer.get();
        internal = (int) numElemsField.get(buffer);
        assertEquals(internal, buffer.length(), "After removal, length() should still match private numElems");
        // Fill to capacity and then add one more (wrap‑around).
        buffer.add("c");
        // overwrites oldest
        buffer.add("d");
        internal = (int) numElemsField.get(buffer);
        assertEquals(internal, buffer.length(), "After wrap‑around, length() should still match private numElems");
    }

    /**
     * Verify that calling {@code length()} on a freshly cloned buffer (using the
     * copy‑constructor) yields the same value as the original, even when the
     * original buffer has been resized.
     */
    @Test
    void lengthMatchesAfterCloneFollowingResize() {
        // Fill original buffer.
        buffer.add("x");
        buffer.add("y");
        buffer.add("z");
        assertLength(buffer, 3);
        // Resize original to a larger size.
        buffer.resize(6);
        assertLength(buffer, 3);
        // Clone after resize.
        CyclicBuffer<String> clone = new CyclicBuffer<>(buffer);
        assertLength(clone, 3);
    }
}
