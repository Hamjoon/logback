package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

// kept to match the template; no mocks are used
@ExtendWith(MockitoExtension.class)
class CyclicBuffer_asList_Test {

    static Stream<Integer> emptyBufferProvider() {
        return Stream.of(1, 5, 10);
    }

    /**
     * Verify that {@code asList()} on an empty buffer returns an empty list
     * and that the returned list is independent from the buffer.
     */
    @Test
    void asListOnEmptyBuffer() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        List<String> list = cb.asList();
        assertTrue(list.isEmpty(), "List should be empty for an empty buffer");
        // Mutating the returned list must not affect the buffer
        list.add("should not affect buffer");
        assertEquals(0, cb.length(), "Buffer length must remain unchanged after mutating the returned list");
    }

    /**
     * Verify that {@code asList()} returns the elements in insertion order
     * when the buffer never wraps.
     */
    @Test
    void asListWithoutWrapping() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(4);
        cb.add(10);
        cb.add(20);
        cb.add(30);
        List<Integer> expected = Arrays.asList(10, 20, 30);
        assertEquals(expected, cb.asList(), "asList should reflect the current buffer contents in order");
    }

    /**
     * Verify that {@code asList()} correctly reflects the buffer contents after it
     * has wrapped around (i.e., when newer elements overwrite the oldest ones).
     */
    @Test
    void asListWithWrapping() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(3);
        // buffer: a
        cb.add("a");
        // buffer: a, b
        cb.add("b");
        // buffer: a, b, c (full)
        cb.add("c");
        // overwrites the oldest ("a") -> buffer: b, c, d
        cb.add("d");
        List<String> expected = Arrays.asList("b", "c", "d");
        assertEquals(expected, cb.asList(), "asList should reflect the wrapped buffer contents in correct order");
    }

    /**
     * Verify that {@code asList()} returns a snapshot – subsequent modifications
     * to the buffer do not affect a previously obtained list.
     */
    @Test
    void asListIsSnapshot() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(2);
        cb.add("first");
        cb.add("second");
        // should contain ["first","second"]
        List<String> snapshot = cb.asList();
        assertEquals(Arrays.asList("first", "second"), snapshot);
        // Change the buffer after the snapshot was taken
        // now buffer contains ["second","third"]
        cb.add("third");
        List<String> newList = cb.asList();
        // Snapshot must stay unchanged
        assertEquals(Arrays.asList("first", "second"), snapshot, "Previously obtained list must remain unchanged after buffer mutation");
        // New list reflects the updated buffer
        assertEquals(Arrays.asList("second", "third"), newList);
    }

    /**
     * Verify that {@code asList()} works correctly after a clear operation.
     */
    @Test
    void asListAfterClear() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(3);
        cb.add(1);
        cb.add(2);
        cb.add(3);
        cb.clear();
        List<Integer> list = cb.asList();
        assertTrue(list.isEmpty(), "List should be empty after the buffer has been cleared");
        assertEquals(0, cb.length(), "Buffer length must be zero after clear");
    }

    /**
     * Group: asList_EmptyBuffer
     * Already covered by {@link #asListOnEmptyBuffer()}, but we keep a
     * parameterised version for completeness.
     */
    @ParameterizedTest(name = "{index} => bufferSize={0}")
    @MethodSource("emptyBufferProvider")
    void asList_EmptyBuffer(int bufferSize) {
        CyclicBuffer<String> cb = new CyclicBuffer<>(bufferSize);
        assertTrue(cb.asList().isEmpty(), "asList() must return an empty list for a newly created buffer");
    }

    /**
     * Group: asList_PartialFill_NoWrap
     * Buffer size > number of inserted elements, no wrap occurs.
     */
    @Test
    void asList_PartialFill_NoWrap() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add("A");
        cb.add("B");
        cb.add("C");
        List<String> expected = Arrays.asList("A", "B", "C");
        assertEquals(expected, cb.asList(), "asList() must return elements in insertion order when no wrap occurs");
    }

    /**
     * Group: asList_FullBuffer_NoWrap
     * Fill the buffer exactly to its capacity; still no wrap.
     */
    @Test
    void asList_FullBuffer_NoWrap() {
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(5);
        cb.add(1);
        cb.add(2);
        cb.add(3);
        cb.add(4);
        cb.add(5);
        List<Integer> expected = Arrays.asList(1, 2, 3, 4, 5);
        assertEquals(expected, cb.asList(), "asList() must return all elements in order when buffer is full but not wrapped");
    }

    /**
     * Group: asList_WrapAround
     * Add more elements than the capacity to force a wrap.
     */
    @Test
    void asList_WrapAround() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        // Add 7 elements: A, B, C, D, E, F, G
        List<String> all = Arrays.asList("A", "B", "C", "D", "E", "F", "G");
        all.forEach(cb::add);
        // Logical content should be the last 5 inserted: C, D, E, F, G
        List<String> expected = Arrays.asList("C", "D", "E", "F", "G");
        assertEquals(expected, cb.asList(), "asList() must reflect the logical order after wrap-around");
    }

    /**
     * Group: asList_AfterClear
     * Already covered by {@link #asListAfterClear()}, but we repeat the scenario
     * with a different element type to ensure type‑agnostic behaviour.
     */
    @Test
    void asList_AfterClear_WithStrings() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(4);
        cb.add("x");
        cb.add("y");
        cb.clear();
        assertTrue(cb.asList().isEmpty(), "asList() must return an empty list after clear, regardless of element type");
    }

    /**
     * Group: asList_ResizeSmaller
     * After resizing to a smaller capacity the buffer should keep the most recent elements.
     */
    @Test
    void asList_ResizeSmaller() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(6);
        // Fill with six distinct elements
        List<String> initial = Arrays.asList("A", "B", "C", "D", "E", "F");
        initial.forEach(cb::add);
        // Resize to a smaller size (3). The buffer should retain the last 3: D, E, F
        cb.resize(3);
        List<String> expected = Arrays.asList("D", "E", "F");
        assertEquals(expected, cb.asList(), "After shrinking, asList() must contain the most recent elements up to the new size");
        assertEquals(3, cb.length(), "Length must reflect the new maxSize after shrinking");
    }

    /**
     * Group: asList_ResizeLarger
     * Resize to a larger capacity after a wrap; logical order must stay unchanged.
     */
    @Test
    void asList_ResizeLarger() {
        // Start with a small buffer that will wrap
        CyclicBuffer<Integer> cb = new CyclicBuffer<>(2);
        cb.add(10);
        cb.add(20);
        // wraps: buffer now holds 20,30
        cb.add(30);
        // Verify pre‑resize state
        assertEquals(Arrays.asList(20, 30), cb.asList(), "Pre‑resize state must be [20,30]");
        // Resize to a larger capacity (5)
        cb.resize(5);
        // The logical content must stay the same
        List<Integer> expected = Arrays.asList(20, 30);
        assertEquals(expected, cb.asList(), "After enlarging, asList() must still reflect the same logical elements");
        assertEquals(2, cb.length(), "Length must remain unchanged after enlarging");
    }

    /**
     * Group: asList_WithNullElements
     * Verify that null values are preserved and appear in the correct positions.
     */
    @Test
    void asList_WithNullElements() {
        CyclicBuffer<String> cb = new CyclicBuffer<>(5);
        cb.add(null);
        cb.add("A");
        cb.add(null);
        List<String> expected = Arrays.asList(null, "A", null);
        assertEquals(expected, cb.asList(), "asList() must include null entries in their proper order");
    }
}