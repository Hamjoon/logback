package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OptionHelper_isNotEmtpy_Test {

    /**
     * Supplies all test cases for {@code isNotEmtpy}.
     *
     * <p>Each {@code Arguments} instance contains:
     * <ul>
     *   <li>the input {@code Object[]}</li>
     *   <li>the expected boolean result</li>
     *   <li>a human‑readable description</li>
     * </ul>
     * </p>
     *
     * @return a stream of arguments for the parameterized test
     */
    static Stream<Arguments> arrayProvider() {
        return Stream.of(// Null array – should be considered empty → false
        Arguments.of(null, false, "When the input array is null, isNotEmtpy should return false."), // Empty array – length 0 → false
        Arguments.of(new Object[0], false, "Empty array (length 0) should return false."), // Non‑empty array with mixed values (String, Integer, null) → true
        Arguments.of(new Object[] { "a", 1, null }, true, "Non‑empty array with mixed elements should return true."), // Single‑element array whose element is null → true (array length > 0)
        Arguments.of(new Object[1], true, "Single‑element array (null element) should return true."), // Array containing only nulls → true (non‑empty by length)
        Arguments.of(new Object[] { null, null }, true, "Array of all nulls should return true."), // Array containing a freshly created non‑null object → true
        Arguments.of(new Object[] { new Object() }, true, "Array containing a non‑null object should return true."), // Array holding a primitive int[] (boxed as Object) → true
        Arguments.of(new Object[] { new int[] { 1, 2, 3 } }, true, "Array holding a primitive int[] (boxed) should return true."), // Mixed‑type array with at least one non‑null element → true
        Arguments.of(new Object[] { "test", null, 42 }, true, "Mixed‑type array with at least one non‑null element should return true."));
    }

    @Test
    void whenArrayIsNull_thenIsNotEmtpyReturnsFalse() {
        Object[] array = null;
        assertFalse(OptionHelper.isNotEmtpy(array), "isNotEmtpy should return false for a null array");
    }

    @Test
    void whenArrayIsEmpty_thenIsNotEmtpyReturnsFalse() {
        Object[] array = new Object[0];
        assertFalse(OptionHelper.isNotEmtpy(array), "isNotEmtpy should return false for an empty array");
    }

    @Test
    void whenArrayHasOneElement_thenIsNotEmtpyReturnsTrue() {
        Object[] array = new Object[] { null };
        assertTrue(OptionHelper.isNotEmtpy(array), "isNotEmtpy should return true for a non‑empty array, even if the element is null");
    }

    @Test
    void whenArrayHasMultipleElements_thenIsNotEmtpyReturnsTrue() {
        Object[] array = new Object[] { "a", 123, new Object() };
        assertTrue(OptionHelper.isNotEmtpy(array), "isNotEmtpy should return true for a non‑empty array with several elements");
    }

    @Test
    void whenArrayContainsOnlyNulls_thenIsNotEmtpyReturnsTrue() {
        Object[] array = new Object[] { null, null, null };
        assertTrue(OptionHelper.isNotEmtpy(array), "isNotEmtpy should return true for a non‑empty array even if all elements are null");
    }

    /**
     * Parameterized test that verifies the behaviour of {@code isNotEmtpy}.
     *
     * @param array       the array to be passed to {@code isNotEmtpy}
     * @param expected    the expected boolean result
     * @param description a short description used as the test name
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("arrayProvider")
    void testIsNotEmtpy(Object[] array, boolean expected, String description) {
        // Act
        boolean result = OptionHelper.isNotEmtpy(array);
        // Assert
        assertEquals(expected, result, description);
    }
}
