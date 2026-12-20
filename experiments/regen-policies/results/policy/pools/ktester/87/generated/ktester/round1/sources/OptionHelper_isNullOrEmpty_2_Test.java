package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class OptionHelper_isNullOrEmpty_2_Test {

    /**
     * Provides test data for {@link #isNullOrEmptyVarious(Object[], boolean)}.
     *
     * @return a stream of arguments containing an {@code Object[]} and the expected result
     */
    static Stream<Arguments> arrayProvider() {
        return Stream.of(// null array → true
        Arguments.of(null, true), // empty array → true
        Arguments.of(new Object[0], true), // non‑empty array with mixed contents (including null) → false
        Arguments.of(new Object[] { "a", null, 123 }, false), // array of length 5, all elements are null → false
        Arguments.of(new Object[5], false), // single‑element array containing a null value → false
        Arguments.of(new Object[] { null }, false), // array with empty string and a space → false
        Arguments.of(new Object[] { "", " " }, false), // array whose elements are themselves arrays → false
        Arguments.of(new Object[] { new int[] { 1, 2 }, new String[] { "x" } }, false));
    }

    @Test
    @DisplayName("isNullOrEmpty should return true for a null array")
    void returnsTrueWhenArrayIsNull() {
        Object[] array = null;
        assertTrue(OptionHelper.isNullOrEmpty(array), "Expected true when the input array is null");
    }

    @Test
    @DisplayName("isNullOrEmpty should return true for an empty array")
    void returnsTrueWhenArrayIsEmpty() {
        Object[] array = new Object[0];
        assertTrue(OptionHelper.isNullOrEmpty(array), "Expected true when the input array has length 0");
    }

    @Test
    @DisplayName("isNullOrEmpty should return false for a non‑empty array")
    void returnsFalseWhenArrayHasElements() {
        Object[] array = new Object[] { "foo", 42, new Object() };
        assertFalse(OptionHelper.isNullOrEmpty(array), "Expected false when the input array contains at least one element");
    }

    @Test
    @DisplayName("isNullOrEmpty should return false for an array containing null elements")
    void returnsFalseWhenArrayContainsNullElements() {
        Object[] array = new Object[] { null };
        assertFalse(OptionHelper.isNullOrEmpty(array), "Expected false when the array length is > 0 even if its elements are null");
    }

    /**
     * Parameterized test that covers the majority of input‑array scenarios.
     *
     * @param array    the array to pass to {@code isNullOrEmpty}
     * @param expected the expected boolean result
     */
    @ParameterizedTest(name = "[{index}] array={0}, expected={1}")
    @MethodSource("arrayProvider")
    @DisplayName("isNullOrEmpty should return the correct boolean for various arrays")
    void isNullOrEmptyVarious(Object[] array, boolean expected) {
        assertEquals(expected, OptionHelper.isNullOrEmpty(array), () -> "Unexpected result for array: " + java.util.Arrays.toString(array));
    }

    @Test
    @DisplayName("isNullOrEmpty should not modify the input array")
    void isNullOrEmptyDoesNotAlterArray() {
        // Arrange: create a simple array with a single element
        Object[] original = new Object[] { "test" };
        // Act: invoke the method
        boolean result = OptionHelper.isNullOrEmpty(original);
        // Assert: method returns false and the array content remains unchanged
        assertFalse(result, "Expected false for a non‑empty array");
        assertEquals(1, original.length, "Array length should remain unchanged");
        assertEquals("test", original[0], "Array element should remain unchanged");
    }
}