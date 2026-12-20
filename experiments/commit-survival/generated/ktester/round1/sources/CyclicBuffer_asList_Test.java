package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link CyclicBuffer#asList()} and related behaviour.
 *
 * The original {@code CyclicBuffer} implementation lives in the main source set.
 * This test class only contains test logic – it does **not** re‑implement the
 * buffer itself.
 */
@ExtendWith(MockitoExtension.class)
class CyclicBufferAsListTest {

    private CyclicBuffer<String> buffer;

    @BeforeEach
    void setupBeforeEach() {
        // default buffer (size 3) – tests that need a different size will create their own instance
        buffer = new CyclicBuffer<>(3);
    }

    @AfterEach
    void teardownAfterEach() {
        // clear the buffer to avoid any side‑effects between tests
        buffer.clear();
    }

    /**
     * Provides scenarios for wrap‑around tests.
     */
    private static Stream<Arguments> provideWrapAroundScenarios() {
        return Stream.of(
                // size 4, add 1..6 => last 4 elements are 3,4,5,6
                Arguments.of(4, Arrays.asList(1, 2, 3, 4, 5, 6), Arrays.asList(3, 4, 5, 6)),
                // size 2, add 10,20,30 => last 2 elements are 20,30
                Arguments.of(2, Arrays.asList(10, 20, 30), Arrays.asList(20, 30))
        );
    }

    @Test
    void asListWhenBufferIsEmpty() {
        assertEquals(0, buffer.length(), "Buffer should be empty initially");
        List<String> result = buffer.asList();
        assertTrue(result.isEmpty(), "asList() should return an empty list for an empty buffer");
    }

    @Test
    void asListWhenBufferIsPartiallyFilled() {
        buffer.add("zero");
        buffer.add("one");
        assertEquals(2, buffer.length());
        List<String> result = buffer.asList();
        List<String> expected = Arrays.asList("zero", "one");
        assertEquals(expected, result);
    }

    @Test
    void asListWhenBufferIsFullAndWrapsAround() {
        buffer.add("zero");
        buffer.add("one");
        buffer.add("two");   // buffer now full (size = 3)
        buffer.add("three"); // overwrites "zero"
        List<String> expected = Arrays.asList("one", "two", "three");
        assertEquals(expected, buffer.asList());
    }

    @Test
    void asListReturnsANewListInstance() {
        buffer.add("alpha");
        buffer.add("beta");
        List<String> listCopy = buffer.asList();
        listCopy.add("gamma"); // mutate the copy
        assertEquals(2, buffer.length(), "Modifying the list returned by asList() must not affect the buffer");
        List<String> expected = Arrays.asList("alpha", "beta");
        assertEquals(expected, buffer.asList(), "Buffer contents should remain unchanged");
    }

    @Test
    void asListPartialBufferWithoutWrapAround() {
        CyclicBuffer<String> buf = new CyclicBuffer<>(5);
        buf.add("A");
        buf.add("B");
        buf.add("C");
        List<String> expected = Arrays.asList("A", "B", "C");
        assertEquals(expected, buf.asList(), "Partial buffer without wrap‑around should preserve insertion order");
    }

    @Test
    void asListFullBufferWithWrapAround() {
        CyclicBuffer<Integer> buf = new CyclicBuffer<>(5);
        for (int i = 1; i <= 7; i++) {
            buf.add(i);
        }
        List<Integer> expected = Arrays.asList(3, 4, 5, 6, 7);
        assertEquals(expected, buf.asList(), "After wrap‑around the logical contents must be the last 5 elements");
    }

    @Test
    void asListResizeLargerAfterBeingFull() {
        CyclicBuffer<Integer> buf = new CyclicBuffer<>(5);
        for (int i = 1; i <= 5; i++) {
            buf.add(i);
        }
        // enlarge
        buf.resize(10);
        buf.add(6);
        buf.add(7);
        List<Integer> expected = Arrays.asList(1, 2, 3, 4, 5, 6, 7);
        assertEquals(expected, buf.asList(), "Resizing larger must preserve existing order and allow new elements");
    }

    @Test
    void asListResizeSmallerTruncatesOldest() {
        CyclicBuffer<Integer> buf = new CyclicBuffer<>(10);
        for (int i = 1; i <= 8; i++) {
            buf.add(i);
        }
        // shrink
        buf.resize(5);
        List<Integer> expected = Arrays.asList(4, 5, 6, 7, 8);
        assertEquals(expected, buf.asList(), "Resizing smaller must keep the most recent 'maxSize' elements");
    }

    @Test
    void asListAfterClearBuffer() {
        buffer.add("x");
        buffer.add("y");
        buffer.add("z");
        assertEquals(3, buffer.length());
        buffer.clear();
        assertEquals(0, buffer.length(), "Buffer length should be zero after clear()");
        List<String> result = buffer.asList();
        assertTrue(result.isEmpty(), "asList() must return an empty list after clear()");
    }

    @Test
    void asListReturnedListIsIndependentCopy() {
        CyclicBuffer<String> buf = new CyclicBuffer<>(3);
        buf.add("one");
        buf.add("two");
        buf.add("three");
        List<String> copy = buf.asList();
        copy.remove(0);
        assertEquals(3, buf.length(), "Original buffer length must stay unchanged");
        List<String> expected = Arrays.asList("one", "two", "three");
        assertEquals(expected, buf.asList(), "Original buffer contents must stay unchanged");
    }

    @Test
    void asListCorruptedStateNumElemsExceedsMaxSizeThrowsException() throws Exception {
        CyclicBuffer<Integer> buf = new CyclicBuffer<>(5);
        buf.add(1);
        buf.add(2);
        buf.add(3);
        assertEquals(3, buf.length());

        // Corrupt internal state via reflection
        Field numElemsField = CyclicBuffer.class.getDeclaredField("numElems");
        numElemsField.setAccessible(true);
        numElemsField.setInt(buf, 6); // illegal: > maxSize

        assertThrows(IndexOutOfBoundsException.class, buf::asList,
                "When internal numElems exceeds maxSize, asList() should throw IndexOutOfBoundsException");
    }

    @ParameterizedTest(name = "{index} => maxSize={0}, adds={1}, expected={2}")
    @MethodSource("provideWrapAroundScenarios")
    void asListParameterizedWrapAround(int maxSize, List<Integer> adds, List<Integer> expected) {
        CyclicBuffer<Integer> buf = new CyclicBuffer<>(maxSize);
        adds.forEach(buf::add);
        assertEquals(expected, buf.asList());
    }
}