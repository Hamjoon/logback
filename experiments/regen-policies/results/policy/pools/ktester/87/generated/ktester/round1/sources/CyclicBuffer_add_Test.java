package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class CyclicBuffer_add_Test {

    private static final int DEFAULT_MAX = 3;

    private CyclicBuffer<String> buffer;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh buffer for each test.
        buffer = new CyclicBuffer<>(DEFAULT_MAX);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the buffer is cleared after each test to avoid cross‑test contamination.
        buffer.clear();
    }

    /**
     * Helper that checks the logical size of the buffer.
     */
    private void assertSize(int expected) {
        assertEquals(expected, buffer.length(), () -> "Expected buffer length " + expected + " but was " + buffer.length());
    }

    private static Stream<Arguments> provideAddSingleElement() {
        return Stream.of(Arguments.of("Add a single element to an empty buffer of size 5.", "A", List.of("A")));
    }

    private static Stream<Arguments> provideAddUpToCapacity() {
        return Stream.of(Arguments.of("Fill a buffer of maxSize=3 with three distinct elements (A, B, C). After the third add the buffer should contain the three elements in insertion order.", "C", List.of("A", "B", "C")), Arguments.of("Second add in the same scenario – after adding B the buffer should hold A then B.", "B", List.of("A", "B")), Arguments.of("Third add – buffer reaches its maxSize, length should be 3 and order should be A, B, C.", "C", List.of("A", "B", "C")));
    }

    private static Stream<Arguments> provideAddBeyondCapacityOverwrite() {
        return Stream.of(Arguments.of("Add a fourth element to a full buffer of size 3 (previously containing A, B, C). The oldest element (A) must be overwritten, resulting in B, C, D in that order.", "D", List.of("B", "C", "D")), Arguments.of("Add a fifth element; after overwriting the next oldest (B) the buffer should contain C, D, E.", "E", List.of("C", "D", "E")));
    }

    private static Stream<Arguments> provideAddNullElement() {
        return Stream.of(Arguments.of("Add a null reference to an empty buffer. The buffer should store the null value and return it when inspected.", null, List.of((String) null)));
    }

    private static Stream<Arguments> provideAddWithSizeOneBuffer() {
        return Stream.of(Arguments.of("Create a buffer with maxSize=1 and add element X. Buffer should contain X.", "X", List.of("X")), Arguments.of("Add a second element Y to the size‑1 buffer. The previous element X must be overwritten, leaving only Y.", "Y", List.of("Y")));
    }

    private static Stream<Arguments> provideAddWrapAroundIndices() {
        return Stream.of(Arguments.of("After the first add to a buffer of size 3, `last` should advance to 1, `first` stays 0 and `numElems` becomes 1.", "A", 1, 0, 1), Arguments.of("Second add – `last` becomes 2, `first` still 0, `numElems` is 2.", "B", 2, 0, 2), Arguments.of("Third add fills the buffer; `last` wraps to 0, `first` remains 0, `numElems` reaches maxSize.", "C", 0, 0, 3), Arguments.of("Adding a fourth element overwrites the oldest; both `last` and `first` advance to 1 while `numElems` stays at maxSize.", "D", 1, 1, 3));
    }

    @Test
    void addWithinCapacityIncrementsSize() {
        assertSize(0);
        buffer.add("A");
        assertSize(1);
        buffer.add("B");
        assertSize(2);
        buffer.add("C");
        assertSize(3);
    }

    @Test
    void addBeyondCapacityKeepsMaxSizeAndOverwritesOldest() {
        // Fill to capacity
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");
        assertSize(3);
        // Add a fourth element – the buffer should overwrite "first"
        buffer.add("fourth");
        assertSize(3);
        // The order now should be: second, third, fourth
        // removes "second"
        assertEquals("second", buffer.get());
        assertSize(2);
        // removes "third"
        assertEquals("third", buffer.get());
        assertSize(1);
        // removes "fourth"
        assertEquals("fourth", buffer.get());
        assertSize(0);
    }

    @Test
    void addWithSizeOneAlwaysKeepsOnlyLastElement() {
        CyclicBuffer<String> oneSlot = new CyclicBuffer<>(1);
        oneSlot.add("A");
        assertEquals(1, oneSlot.length());
        oneSlot.add("B");
        assertEquals(1, oneSlot.length());
        // The only element should now be "B"
        assertEquals("B", oneSlot.get());
        assertEquals(0, oneSlot.length());
    }

    @Test
    void addNullElementIsHandledGracefully() {
        buffer.add(null);
        assertSize(1);
        assertNull(buffer.get(), "The retrieved element should be null");
        assertSize(0);
    }

    @Test
    void addMultipleWrapAroundCyclesCorrectly() {
        // Add more than twice the capacity to force several wrap‑arounds
        for (int i = 0; i < 10; i++) {
            buffer.add("e" + i);
        }
        // After many adds, the buffer should contain the last three elements
        assertSize(3);
        assertEquals("e7", buffer.get());
        assertEquals("e8", buffer.get());
        assertEquals("e9", buffer.get());
        assertSize(0);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: addSingleElement – {0}")
    @MethodSource("provideAddSingleElement")
    void addSingleElement(String description, String event, List<String> expected) {
        buffer.add(event);
        assertEquals(expected, buffer.asList(), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: addUpToCapacity – {0}")
    @MethodSource("provideAddUpToCapacity")
    void addUpToCapacity(String description, String event, List<String> expected) {
        // The buffer is freshly created in @BeforeEach (size 3). For the
        // "size 5" scenario we need a fresh buffer of that size.
        CyclicBuffer<String> buf = description.contains("size 5") ? new CyclicBuffer<>(5) : buffer;
        buf.add(event);
        assertEquals(expected, buf.asList(), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: addBeyondCapacityOverwrite – {0}")
    @MethodSource("provideAddBeyondCapacityOverwrite")
    void addBeyondCapacityOverwrite(String description, String event, List<String> expected) {
        // Pre‑populate the buffer with A, B, C
        buffer.add("A");
        buffer.add("B");
        buffer.add("C");
        // this is the element that triggers the overwrite
        buffer.add(event);
        assertEquals(expected, buffer.asList(), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: addNullElement – {0}")
    @MethodSource("provideAddNullElement")
    void addNullElement(String description, String event, List<String> expected) {
        buffer.add(event);
        assertEquals(expected, buffer.asList(), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: addWithSizeOneBuffer – {0}")
    @MethodSource("provideAddWithSizeOneBuffer")
    void addWithSizeOneBuffer(String description, String event, List<String> expected) {
        CyclicBuffer<String> oneSlot = new CyclicBuffer<>(1);
        oneSlot.add(event);
        assertEquals(expected, oneSlot.asList(), description);
    }

    // -----------------------------------------------------------------
    @ParameterizedTest(name = "{index}: addWrapAroundIndices – {0}")
    @MethodSource("provideAddWrapAroundIndices")
    void addWrapAroundIndices(String description, String event, int expectedLast, int expectedFirst, int expectedNumElems) throws Exception {
        // Use a buffer of size 3 for all cases.
        buffer.add(event);
        // The fields are package‑private, so we can access them directly.
        // However, to keep the test robust we retrieve them via reflection.
        Field lastField = CyclicBuffer.class.getDeclaredField("last");
        Field firstField = CyclicBuffer.class.getDeclaredField("first");
        Field numElemsField = CyclicBuffer.class.getDeclaredField("numElems");
        lastField.setAccessible(true);
        firstField.setAccessible(true);
        numElemsField.setAccessible(true);
        int actualLast = (int) lastField.get(buffer);
        int actualFirst = (int) firstField.get(buffer);
        int actualNumElems = (int) numElemsField.get(buffer);
        assertEquals(expectedLast, actualLast, () -> "After adding " + event + ", expected last=" + expectedLast + " but was " + actualLast);
        assertEquals(expectedFirst, actualFirst, () -> "After adding " + event + ", expected first=" + expectedFirst + " but was " + actualFirst);
        assertEquals(expectedNumElems, actualNumElems, () -> "After adding " + event + ", expected numElems=" + expectedNumElems + " but was " + actualNumElems);
    }

    // -----------------------------------------------------------------
    @Test
    void addWhenArrayIsNull_throwsNPE() {
        // Create a normal buffer and then corrupt its internal array.
        // direct access because test class is in the same package
        buffer.ea = null;
        assertThrows(NullPointerException.class, () -> buffer.add("A"), "Adding to a buffer with a null internal array should throw NullPointerException");
    }

    // -----------------------------------------------------------------
    @Test
    void addWhenMaxSizeIsZero_throwsAIOOBE() {
        CyclicBuffer<String> zeroSize = new CyclicBuffer<>(0);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> zeroSize.add("A"), "Adding to a zero‑size buffer should throw ArrayIndexOutOfBoundsException");
    }

    // -----------------------------------------------------------------
    @Test
    void addWhenMaxSizeIsNegative_throwsNegativeArraySize() {
        // The constructor itself should fail because it tries to allocate an array of negative length.
        assertThrows(NegativeArraySizeException.class, () -> new CyclicBuffer<String>(-1), "Creating a buffer with a negative maxSize must throw NegativeArraySizeException");
    }

    // -----------------------------------------------------------------
    @Test
    void addWhenInternalIndicesOverflow_throwsAIOOBE() throws Exception {
        // Prepare a buffer of size 3 and manually set `last` to Integer.MAX_VALUE.
        CyclicBuffer<String> overflowBuf = new CyclicBuffer<>(3);
        Field lastField = CyclicBuffer.class.getDeclaredField("last");
        lastField.setAccessible(true);
        lastField.setInt(overflowBuf, Integer.MAX_VALUE);
        // The next ++last will wrap to Integer.MIN_VALUE, which is out of bounds for the array.
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> overflowBuf.add("A"), "When internal index overflows, add should throw ArrayIndexOutOfBoundsException");
    }
}
