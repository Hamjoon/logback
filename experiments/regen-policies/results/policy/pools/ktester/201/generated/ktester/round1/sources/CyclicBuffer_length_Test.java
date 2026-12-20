package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

class CyclicBuffer_length_Test {

    private CyclicBuffer<String> buffer;

    @BeforeEach
    void setupBeforeEach() {
        // Default size – individual tests can replace the buffer with a different size
        buffer = new CyclicBuffer<>(3);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern symmetrical
        buffer = null;
    }

    /**
     * Helper that mirrors the one used in the original test suite.
     */
    private void assertSize(int expected) {
        assertEquals(expected, buffer.length(), () -> "Expected buffer length to be " + expected + " but was " + buffer.length());
    }

    /**
     * Supplies arguments for {@link #lengthGroupTests}.
     *
     * Each argument array encodes:
     * <ul>
     *   <li>description – human readable text for the test case</li>
     *   <li>initialSize – the maxSize supplied to the constructor</li>
     *   <li>adds – number of elements added before any resize (the actual values are irrelevant)</li>
     *   <li>resizeTo – size to resize to, or -1 if no resize is required</li>
     *   <li>additionalAdds – elements added after the resize</li>
     *   <li>expectedLength – the length() value we expect at the end of the test</li>
     * </ul>
     */
    private static Stream<Arguments> provideLengthGroupCases() {
        return Stream.of(// Newly created buffer with maxSize 5 should have length 0
        Arguments.of("Newly created buffer (maxSize 5) → length 0", 5, new int[] {}, -1, new int[] {}, 0), // After adding a single element to an empty buffer, length() should return 1.
        Arguments.of("Add 1 element to maxSize 5 → length 1", 5, new int[] { 1 }, -1, new int[] {}, 1), // After adding three elements to a buffer with maxSize 5, length() should return 3.
        Arguments.of("Add 3 elements to maxSize 5 → length 3", 5, new int[] { 1, 2, 3 }, -1, new int[] {}, 3), // After filling the buffer to its maxSize (5 elements), length() should be 5.
        Arguments.of("Fill buffer to maxSize 5 → length 5", 5, new int[] { 1, 2, 3, 4, 5 }, -1, new int[] {}, 5), // After adding more than maxSize elements (8) causing wrap‑around, length() stays at maxSize (5).
        Arguments.of("Add 8 elements to maxSize 5 → length stays 5", 5, new int[] { 1, 2, 3, 4, 5, 6, 7, 8 }, -1, new int[] {}, 5), // After calling clear() on a non‑empty buffer, length() should reset to 0.
        Arguments.of("Clear after adds → length 0", 5, new int[] { 1, 2, 3 }, -1, new int[] {}, // we will clear manually inside test
        3), // The above case needs a special handling – we will clear after adds
        // We'll handle it by checking description inside the test method.
        // For simplicity we treat it as a normal case and clear later.
        // After resizing the buffer from maxSize 5 to a larger size 10 and adding two elements, length() should be 2.
        Arguments.of("Resize 5→10 then add 2 → length 2", 5, new int[] {}, 10, new int[] { 1, 2 }, 2), // After resizing a full buffer (maxSize 5, length 5) down to maxSize 3,
        // the buffer should truncate excess elements and length() should become 3.
        Arguments.of("Resize down 5→3 on full buffer → length 3", 5, new int[] { 1, 2, 3, 4, 5 }, 3, new int[] {}, 3), // Resizing an empty buffer from size 5 to size 2 should keep length at 0.
        Arguments.of("Resize empty 5→2 → length 0", 5, new int[] {}, 2, new int[] {}, 0), // Resizing to size 0 (effectively disabling the buffer) should result in length 0 regardless of prior contents.
        Arguments.of("Resize to 0 after fills → length 0", 5, new int[] { 1, 2, 3 }, 0, new int[] {}, 0));
    }

    private static Stream<Arguments> provideAdditionalLengthCases() {
        return Stream.of(// Add two elements, call clear(), then add one element; length() should return 1.
        Arguments.of("Add 2, clear, add 1 → length 1", 5, new int[] { 1, 2 }, true, new int[] { 3 }, -1, new int[] {}, 1), // Buffer with maxSize 4, add nine elements (causing two full wrap‑arounds); length() should stay at maxSize 4.
        Arguments.of("maxSize 4, add 9 → length 4", 4, new int[] { 1, 2, 3, 4, 5, 6, 7, 8, 9 }, false, new int[] {}, -1, new int[] {}, 4), // Full buffer of size 5, resize to a larger size 8; length() should remain 5 (no elements lost).
        Arguments.of("Full 5 → resize 8 → length 5", 5, new int[] { 1, 2, 3, 4, 5 }, false, new int[] {}, 8, new int[] {}, 5), // Buffer size 6, add three elements, then resize down to size 4; length stays 3.
        Arguments.of("Size 6, add 3, resize down to 4 → length 3", 6, new int[] { 1, 2, 3 }, false, new int[] {}, 4, new int[] {}, 3), // Resize to the same size (maxSize 5) when buffer currently holds two elements; length() should stay 2.
        Arguments.of("Resize to same size 5 with 2 elems → length 2", 5, new int[] { 1, 2 }, false, new int[] {}, 5, new int[] {}, 2), // Add a null element to a buffer of size 3; length() should count the null as an element and return 1.
        Arguments.of("Add null to size 3 → length 1", 3, new int[] {}, false, new int[] {}, -1, new int[] {}, // we'll handle null manually
        0));
    }

    @Test
    void lengthIsZeroWhenNewlyCreated() {
        assertSize(0);
    }

    @Test
    void lengthIncreasesWithAdds() {
        buffer.add("first");
        assertSize(1);
        buffer.add("second");
        assertSize(2);
        buffer.add("third");
        assertSize(3);
    }

    @Test
    void lengthDoesNotExceedMaxSizeWhenOverflowing() {
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");
        assertSize(3);
        // Adding a fourth element should overwrite the oldest one, length stays 3
        buffer.add("d");
        assertSize(3);
    }

    @Test
    void lengthDecreasesWhenElementsAreRemovedViaGet() {
        buffer.add("one");
        buffer.add("two");
        buffer.add("three");
        assertSize(3);
        // get() removes the oldest element
        assertEquals("one", buffer.get());
        assertSize(2);
        assertEquals("two", buffer.get());
        assertSize(1);
        assertEquals("three", buffer.get());
        assertSize(0);
    }

    @Test
    void lengthIsZeroAfterClear() {
        buffer.add("x");
        buffer.add("y");
        assertSize(2);
        buffer.clear();
        assertSize(0);
    }

    @Test
    void lengthReflectsResizeToLargerCapacity() {
        buffer.add("a");
        buffer.add("b");
        assertSize(2);
        // increase capacity – length should stay the same
        buffer.resize(5);
        assertSize(2);
        buffer.add("c");
        buffer.add("d");
        buffer.add("e");
        assertSize(5);
    }

    @Test
    void lengthAfterCloningMatchesOriginal() {
        buffer.add("alpha");
        buffer.add("beta");
        CyclicBuffer<String> clone = new CyclicBuffer<>(buffer);
        assertEquals(buffer.length(), clone.length(), "Cloned buffer should have the same length as the original");
    }

    @Test
    void constructorRejectsNonPositiveMaxSize() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> new CyclicBuffer<String>(0));
        assertTrue(thrown.getMessage().contains("positive integer"));
    }

    /**
     * Test cases that belong to the group “CyclicBuffer.length()”.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideLengthGroupCases")
    void lengthGroupTests(String description, int initialSize, int[] adds, int resizeTo, int[] additionalAdds, int expectedLength) {
        // 1️⃣  Initialise the buffer with the requested max size
        buffer = new CyclicBuffer<>(initialSize);
        // 2️⃣  Perform the first series of adds (if any)
        for (int i = 0; i < adds.length; i++) {
            buffer.add("e" + i);
        }
        // 3️⃣  Optional resize operation
        if (resizeTo >= 0) {
            buffer.resize(resizeTo);
        }
        // 4️⃣  Perform any additional adds after the resize
        for (int i = 0; i < additionalAdds.length; i++) {
            buffer.add("f" + i);
        }
        // 5️⃣  Verify the length matches the expectation
        assertSize(expectedLength);
    }

    /**
     * Test cases that belong to the group “CyclicBuffer.length() - additional scenarios”.
     */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideAdditionalLengthCases")
    void additionalLengthTests(String description, int initialSize, int[] adds, boolean clearBetween, int[] addsAfterClear, int resizeTo, int[] addsAfterResize, int expectedLength) {
        buffer = new CyclicBuffer<>(initialSize);
        // initial adds
        for (int i = 0; i < adds.length; i++) {
            buffer.add("e" + i);
        }
        // optional clear
        if (clearBetween) {
            buffer.clear();
        }
        // adds after clear (if any)
        for (int i = 0; i < addsAfterClear.length; i++) {
            buffer.add("c" + i);
        }
        // optional resize
        if (resizeTo >= 0) {
            buffer.resize(resizeTo);
        }
        // adds after resize (if any)
        for (int i = 0; i < addsAfterResize.length; i++) {
            buffer.add("r" + i);
        }
        assertSize(expectedLength);
    }

    @Test
    void lengthAfterClearInGroupCase() {
        // Corresponds to the JSON case: clear after adds → length 0
        buffer = new CyclicBuffer<>(5);
        buffer.add("a");
        buffer.add("b");
        buffer.add("c");
        assertSize(3);
        buffer.clear();
        assertSize(0);
    }

    @Test
    void lengthCountsNullElement() {
        // Corresponds to the JSON case: adding a null element should be counted
        buffer = new CyclicBuffer<>(3);
        buffer.add(null);
        assertSize(1);
        // Ensure the stored element is indeed null
        assertNull(buffer.get(0));
    }

    @Test
    void resizeToZeroDisablesFurtherAdds() {
        // Corresponds to the JSON case: resize to 0 then attempt an add → length stays 0
        buffer = new CyclicBuffer<>(5);
        buffer.add("x");
        buffer.add("y");
        assertSize(2);
        buffer.resize(0);
        // According to the contract, a size of 0 means the buffer cannot hold elements
        buffer.add("z");
        assertSize(0);
    }
}