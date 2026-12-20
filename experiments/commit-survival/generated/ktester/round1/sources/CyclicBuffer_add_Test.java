package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import java.util.Arrays;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class CyclicBuffer_add_Test {

    private static final int CAPACITY = 3;

    private CyclicBuffer<String> buffer;

    /**
     * Test data holder for the “Add when buffer not full” group.
     */
    private static class NotFullCase {

        final String description;

        // events to add before the event under test
        final String[] preAdds;

        // the event we are testing
        final String event;

        final int expectedNumElems;

        final int expectedLast;

        final int expectedFirst;

        // only index 0 is asserted in the spec
        final Object expectedAtIndex0;

        NotFullCase(String description, String[] preAdds, String event, int expectedNumElems, int expectedLast, int expectedFirst, Object expectedAtIndex0) {
            this.description = description;
            this.preAdds = preAdds;
            this.event = event;
            this.expectedNumElems = expectedNumElems;
            this.expectedLast = expectedLast;
            this.expectedFirst = expectedFirst;
            this.expectedAtIndex0 = expectedAtIndex0;
        }
    }

    /**
     * Test data holder for the “Add causing last wrap” group.
     */
    private static class LastWrapCase {

        final String description;

        final String[] preAdds;

        final String event;

        final int expectedNumElems;

        final int expectedLast;

        final int expectedFirst;

        final Object expectedAtIndex2;

        LastWrapCase(String description, String[] preAdds, String event, int expectedNumElems, int expectedLast, int expectedFirst, Object expectedAtIndex2) {
            this.description = description;
            this.preAdds = preAdds;
            this.event = event;
            this.expectedNumElems = expectedNumElems;
            this.expectedLast = expectedLast;
            this.expectedFirst = expectedFirst;
            this.expectedAtIndex2 = expectedAtIndex2;
        }
    }

    /**
     * Test data holder for “Add when buffer full – first increments without wrap”.
     */
    private static class FullFirstIncCase {

        final String description;

        // fills buffer
        final String[] preAdds;

        final String event;

        final int expectedNumElems;

        final int expectedLast;

        final int expectedFirst;

        final Object expectedAtIndex0;

        FullFirstIncCase(String description, String[] preAdds, String event, int expectedNumElems, int expectedLast, int expectedFirst, Object expectedAtIndex0) {
            this.description = description;
            this.preAdds = preAdds;
            this.event = event;
            this.expectedNumElems = expectedNumElems;
            this.expectedLast = expectedLast;
            this.expectedFirst = expectedFirst;
            this.expectedAtIndex0 = expectedAtIndex0;
        }
    }

    /**
     * Test data holder for “Add when buffer full – first wraps to 0”.
     */
    private static class FullFirstWrapCase {

        final String description;

        // series of adds that fill and partially overwrite
        final String[] preAdds;

        final String event;

        final int expectedNumElems;

        final int expectedLast;

        final int expectedFirst;

        final Object expectedAtIndex2;

        FullFirstWrapCase(String description, String[] preAdds, String event, int expectedNumElems, int expectedLast, int expectedFirst, Object expectedAtIndex2) {
            this.description = description;
            this.preAdds = preAdds;
            this.event = event;
            this.expectedNumElems = expectedNumElems;
            this.expectedLast = expectedLast;
            this.expectedFirst = expectedFirst;
            this.expectedAtIndex2 = expectedAtIndex2;
        }
    }

    /**
     * Test data holder for “Add null element when buffer not full”.
     */
    private static class NullNotFullCase {

        final String description;

        final String[] preAdds;

        // null in this case
        final Object event;

        final int expectedNumElems;

        final int expectedLast;

        final int expectedFirst;

        final Object expectedAtIndex0;

        NullNotFullCase(String description, String[] preAdds, Object event, int expectedNumElems, int expectedLast, int expectedFirst, Object expectedAtIndex0) {
            this.description = description;
            this.preAdds = preAdds;
            this.event = event;
            this.expectedNumElems = expectedNumElems;
            this.expectedLast = expectedLast;
            this.expectedFirst = expectedFirst;
            this.expectedAtIndex0 = expectedAtIndex0;
        }
    }

    /**
     * Test data holder for “Add null element when buffer full”.
     */
    private static class NullFullCase {

        final String description;

        // fills buffer
        final String[] preAdds;

        // null
        final Object event;

        final int expectedNumElems;

        final int expectedLast;

        final int expectedFirst;

        final Object expectedAtIndex0;

        NullFullCase(String description, String[] preAdds, Object event, int expectedNumElems, int expectedLast, int expectedFirst, Object expectedAtIndex0) {
            this.description = description;
            this.preAdds = preAdds;
            this.event = event;
            this.expectedNumElems = expectedNumElems;
            this.expectedLast = expectedLast;
            this.expectedFirst = expectedFirst;
            this.expectedAtIndex0 = expectedAtIndex0;
        }
    }

    /**
     * Test data holder for “Add with buffer size one”.
     */
    private static class SizeOneCase {

        final String description;

        // may be empty or contain one element
        final String[] preAdds;

        final String event;

        final int expectedNumElems;

        final int expectedLast;

        final int expectedFirst;

        final Object expectedAtIndex0;

        SizeOneCase(String description, String[] preAdds, String event, int expectedNumElems, int expectedLast, int expectedFirst, Object expectedAtIndex0) {
            this.description = description;
            this.preAdds = preAdds;
            this.event = event;
            this.expectedNumElems = expectedNumElems;
            this.expectedLast = expectedLast;
            this.expectedFirst = expectedFirst;
            this.expectedAtIndex0 = expectedAtIndex0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // fresh buffer for each test
        buffer = new CyclicBuffer<>(CAPACITY);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference – helps GC in large test suites
        buffer = null;
    }

    /**
     * Retrieves a private field value from the given buffer instance.
     */
    private static Object getField(CyclicBuffer<?> buf, String name) {
        try {
            Field f = CyclicBuffer.class.getDeclaredField(name);
            f.setAccessible(true);
            return f.get(buf);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to access field '" + name + "'", e);
        }
    }

    /**
     * Convenience wrapper that returns the internal array as an Object[]
     */
    private static Object[] getArray(CyclicBuffer<?> buf) {
        @SuppressWarnings("unchecked")
        Object[] arr = (Object[]) getField(buf, "ea");
        return arr;
    }

    /**
     * Returns the integer value of a private int field.
     */
    private static int getInt(CyclicBuffer<?> buf, String name) {
        return (int) getField(buf, name);
    }

    static Stream<NotFullCase> notFullCases() {
        return Stream.of(new NotFullCase("Adding first element to an empty buffer", new String[] {}, "A", 1, 1, 0, "A"), new NotFullCase("Adding second element when buffer not yet full", new String[] { "A" }, "B", 2, 2, 0, "B"));
    }

    static Stream<LastWrapCase> lastWrapCases() {
        return Stream.of(new LastWrapCase("Adding third element fills the buffer and wraps last", new String[] { "A", "B" }, "C", 3, 0, 0, "C"));
    }

    static Stream<FullFirstIncCase> fullFirstIncCases() {
        return Stream.of(new FullFirstIncCase("Buffer full, adding D overwrites oldest without wrap", new String[] { "A", "B", "C" }, "D", 3, 1, 1, "D"));
    }

    static Stream<FullFirstWrapCase> fullFirstWrapCases() {
        return Stream.of(new FullFirstWrapCase("After several overwrites, adding F wraps both last and first", new String[] { "A", "B", "C", "D", "E" }, "F", 3, 0, 0, "F"));
    }

    static Stream<NullNotFullCase> nullNotFullCases() {
        return Stream.of(new NullNotFullCase("Adding null to empty buffer of size 3", new String[] {}, null, 1, 1, 0, null));
    }

    static Stream<NullFullCase> nullFullCases() {
        return Stream.of(new NullFullCase("Adding null when buffer size 3 is already full", new String[] { "A", "B", "C" }, null, 3, 1, 1, null));
    }

    static Stream<SizeOneCase> sizeOneCases() {
        return Stream.of(new SizeOneCase("First add to size‑1 buffer", new String[] {}, "X", 1, 0, 0, "X"), new SizeOneCase("Second add overwrites the sole slot", new String[] { "X" }, "Y", 1, 0, 0, "Y"));
    }

    /**
     * Verify that adding elements up to the capacity increases the size correctly.
     */
    @Test
    void addUpToCapacityIncreasesSize() {
        assertEquals(0, buffer.length());
        buffer.add("A");
        assertEquals(1, buffer.length());
        buffer.add("B");
        assertEquals(2, buffer.length());
        buffer.add("C");
        assertEquals(3, buffer.length());
        // The internal order should be the same as insertion when not wrapped
        List<String> expected = Arrays.asList("A", "B", "C");
        assertEquals(expected, buffer.asList());
    }

    /**
     * When the buffer is full, adding a new element should overwrite the oldest one
     * and keep the size constant.
     */
    @Test
    void addBeyondCapacityWrapsAround() {
        // Fill the buffer
        buffer.add("first");
        buffer.add("second");
        buffer.add("third");
        assertEquals(3, buffer.length());
        // Add fourth element – this should overwrite "first"
        buffer.add("fourth");
        assertEquals(3, buffer.length());
        // The buffer now contains second, third, fourth in that order
        List<String> expected = Arrays.asList("second", "third", "fourth");
        assertEquals(expected, buffer.asList());
        // Verify get() (which returns the most recent element) works
        assertEquals("fourth", buffer.get());
        // Verify indexed access
        assertEquals("second", buffer.get(0));
        assertEquals("third", buffer.get(1));
        assertEquals("fourth", buffer.get(2));
    }

    /**
     * With a capacity of one, each add should replace the previous element.
     */
    @Test
    void singleElementCapacityReplacesPrevious() {
        CyclicBuffer<String> oneSlot = new CyclicBuffer<>(1);
        oneSlot.add("one");
        assertEquals(1, oneSlot.length());
        assertEquals("one", oneSlot.get());
        oneSlot.add("two");
        assertEquals(1, oneSlot.length());
        assertEquals("two", oneSlot.get());
        // asList should contain only the latest element
        assertEquals(Arrays.asList("two"), oneSlot.asList());
    }

    /**
     * Adding null values should be allowed and treated like any other element.
     */
    @Test
    void addNullElements() {
        buffer.add(null);
        assertEquals(1, buffer.length());
        assertNull(buffer.get());
        buffer.add("non-null");
        assertEquals(2, buffer.length());
        assertEquals("non-null", buffer.get());
        // Verify the internal order via asList()
        List<String> expected = Arrays.asList(null, "non-null");
        assertEquals(expected, buffer.asList());
    }

    /**
     * Verify that after a series of adds and removes (via get()), the buffer
     * continues to behave correctly.
     */
    @Test
    void mixedAddsAndGetsMaintainConsistency() {
        buffer.add("a");
        buffer.add("b");
        // buffer full now
        buffer.add("c");
        // Remove the most recent element
        assertEquals("c", buffer.get());
        assertEquals(2, buffer.length());
        // Add another element – should go to the position previously occupied by "c"
        buffer.add("d");
        assertEquals(3, buffer.length());
        // Expected order: a, b, d
        List<String> expected = Arrays.asList("a", "b", "d");
        assertEquals(expected, buffer.asList());
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("notFullCases")
    void addWhenBufferNotFull(NotFullCase tc) throws Exception {
        // Arrange: create a fresh buffer with capacity 3
        CyclicBuffer<String> buf = new CyclicBuffer<>(3);
        // Apply any pre‑adds required by the case
        for (String s : tc.preAdds) {
            buf.add(s);
        }
        // Act: add the event under test
        buf.add(tc.event);
        // Assert internal state via reflection
        assertEquals(tc.expectedNumElems, getInt(buf, "numElems"), "numElems should match");
        assertEquals(tc.expectedLast, getInt(buf, "last"), "last index should match");
        assertEquals(tc.expectedFirst, getInt(buf, "first"), "first index should match");
        Object[] arr = getArray(buf);
        // The spec only checks index 0 for these two cases
        assertEquals(tc.expectedAtIndex0, arr[0], "ea[0] should contain the expected value");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("lastWrapCases")
    void addCausingLastWrap(LastWrapCase tc) {
        CyclicBuffer<String> buf = new CyclicBuffer<>(3);
        for (String s : tc.preAdds) {
            buf.add(s);
        }
        buf.add(tc.event);
        assertEquals(tc.expectedNumElems, getInt(buf, "numElems"));
        assertEquals(tc.expectedLast, getInt(buf, "last"));
        assertEquals(tc.expectedFirst, getInt(buf, "first"));
        assertEquals(tc.expectedAtIndex2, getArray(buf)[2]);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("fullFirstIncCases")
    void addWhenFullFirstIncrementsWithoutWrap(FullFirstIncCase tc) {
        CyclicBuffer<String> buf = new CyclicBuffer<>(3);
        for (String s : tc.preAdds) {
            buf.add(s);
        }
        buf.add(tc.event);
        assertEquals(tc.expectedNumElems, getInt(buf, "numElems"));
        assertEquals(tc.expectedLast, getInt(buf, "last"));
        assertEquals(tc.expectedFirst, getInt(buf, "first"));
        assertEquals(tc.expectedAtIndex0, getArray(buf)[0]);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("fullFirstWrapCases")
    void addWhenFullFirstWraps(FullFirstWrapCase tc) {
        CyclicBuffer<String> buf = new CyclicBuffer<>(3);
        for (String s : tc.preAdds) {
            buf.add(s);
        }
        buf.add(tc.event);
        assertEquals(tc.expectedNumElems, getInt(buf, "numElems"));
        assertEquals(tc.expectedLast, getInt(buf, "last"));
        assertEquals(tc.expectedFirst, getInt(buf, "first"));
        assertEquals(tc.expectedAtIndex2, getArray(buf)[2]);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullNotFullCases")
    void addNullWhenBufferNotFull(NullNotFullCase tc) {
        CyclicBuffer<String> buf = new CyclicBuffer<>(3);
        for (String s : tc.preAdds) {
            buf.add(s);
        }
        // event is null
        buf.add((String) tc.event);
        assertEquals(tc.expectedNumElems, getInt(buf, "numElems"));
        assertEquals(tc.expectedLast, getInt(buf, "last"));
        assertEquals(tc.expectedFirst, getInt(buf, "first"));
        assertNull(getArray(buf)[0]);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("nullFullCases")
    void addNullWhenBufferFull(NullFullCase tc) {
        CyclicBuffer<String> buf = new CyclicBuffer<>(3);
        for (String s : tc.preAdds) {
            buf.add(s);
        }
        buf.add((String) tc.event);
        assertEquals(tc.expectedNumElems, getInt(buf, "numElems"));
        assertEquals(tc.expectedLast, getInt(buf, "last"));
        assertEquals(tc.expectedFirst, getInt(buf, "first"));
        assertNull(getArray(buf)[0]);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("sizeOneCases")
    void addWithSizeOneBuffer(SizeOneCase tc) {
        CyclicBuffer<String> buf = new CyclicBuffer<>(1);
        for (String s : tc.preAdds) {
            buf.add(s);
        }
        buf.add(tc.event);
        assertEquals(tc.expectedNumElems, getInt(buf, "numElems"));
        assertEquals(tc.expectedLast, getInt(buf, "last"));
        assertEquals(tc.expectedFirst, getInt(buf, "first"));
        assertEquals(tc.expectedAtIndex0, getArray(buf)[0]);
    }

    @Test
    void addWithZeroMaxSizeThrowsArrayIndexOutOfBoundsException() {
        CyclicBuffer<String> buf = new CyclicBuffer<>(0);
        assertThrows(ArrayIndexOutOfBoundsException.class, () -> buf.add("A"));
    }

//     @Test
//     void addWithoutPriorResizeThrowsNullPointerException() {
//         CyclicBuffer<String> buf = new CyclicBuffer<String>();
//         // No call to resize() – internal array `ea` stays null
//         assertThrows(NullPointerException.class, () -> buf.add("A"));
//     }
}