package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class OptionHelper_isNotEmtpy_Test {

    /**
     * Supplies the test data for {@link #isNotEmtpy_variousInputs(Object[], boolean, String)}.
     *
     * The data mirrors the JSON cases supplied with the kata.
     */
    private static Stream<Arguments> provideArraysForIsNotEmtpy() {
        return Stream.of(// null reference
        Arguments.of(null, false, "When the input array reference is null, should return false."), // empty array
        Arguments.of(new Object[0], false, "When the input array has length 0, should return false."), // single non‑null element
        Arguments.of(new Object[] { "element" }, true, "Array with one non‑null element should return true."), // single null element
        Arguments.of(new Object[] { null }, true, "Array with a sole null element should still be considered non‑empty."), // multiple string elements
        Arguments.of(new Object[] { "a", "b", "c" }, true, "Array with multiple elements should return true."), // multiple null elements
        Arguments.of(new Object[] { null, null, null }, true, "Array length > 0 but all elements null – should be true."), // outer array containing an empty string array: [['']]
        Arguments.of(new Object[] { new String[] { "" } }, true, "Outer array length 1 containing an empty‑string array should be true."), // outer array containing a string array with two empty strings: [['', '']]
        Arguments.of(new Object[] { new String[] { "", "" } }, true, "Outer array length 1 containing a string array (even if empty strings) should be true."), // outer array containing a single empty string: ['']
        Arguments.of(new Object[] { "" }, true, "Array with one element that is an empty string should be true."), // array of boxed integers
        Arguments.of(new Object[] { Integer.valueOf(123), Integer.valueOf(456) }, true, "Array of boxed integers should be true."), // custom objects
        Arguments.of(new Object[] { new Object(), new Object() }, true, "Array containing two distinct custom objects should be true."), // three‑level nested empty arrays: [[[]]]
        Arguments.of(new Object[] { new Object[] { new Object[0] } }, true, "Three‑level nested empty arrays – outermost length 1 – should be true."), // mixed null and non‑null elements
        Arguments.of(new Object[] { null, "valid", null }, true, "Mixed null and non‑null elements – length > 0 – should be true."));
    }

    @Test
    void whenArrayIsNull_thenIsNotEmtpyReturnsFalse() {
        // given
        Object[] array = null;
        // when
        boolean result = OptionHelper.isNotEmtpy(array);
        // then
        assertFalse(result, "isNotEmtpy should return false for a null array");
    }

    @Test
    void whenArrayIsEmpty_thenIsNotEmtpyReturnsFalse() {
        // given
        Object[] array = new Object[0];
        // when
        boolean result = OptionHelper.isNotEmtpy(array);
        // then
        assertFalse(result, "isNotEmtpy should return false for an empty array");
    }

    @Test
    void whenArrayHasOneNonNullElement_thenIsNotEmtpyReturnsTrue() {
        // given
        Object[] array = new Object[] { "element" };
        // when
        boolean result = OptionHelper.isNotEmtpy(array);
        // then
        assertTrue(result, "isNotEmtpy should return true for a non‑empty array");
    }

    @Test
    void whenArrayHasMultipleElements_thenIsNotEmtpyReturnsTrue() {
        // given
        Object[] array = new Object[] { "first", 42, new Object() };
        // when
        boolean result = OptionHelper.isNotEmtpy(array);
        // then
        assertTrue(result, "isNotEmtpy should return true for an array with several elements");
    }

    @Test
    void whenArrayContainsOnlyNullElements_thenIsNotEmtpyReturnsTrue() {
        // given
        Object[] array = new Object[] { null, null };
        // when
        boolean result = OptionHelper.isNotEmtpy(array);
        // then
        // The contract of isNotEmtpy is based on length, not on element content.
        assertTrue(result, "isNotEmtpy should return true for an array whose length > 0 even if all elements are null");
    }

    /**
     * Parameterized test that iterates over every scenario described in the
     * supplied JSON test matrix. Each {@link Arguments} instance contains:
     * <ul>
     *   <li>the array to be passed to {@link OptionHelper#isNotEmtpy(Object[])}</li>
     *   <li>the expected boolean result</li>
     *   <li>a short description (used as the test name)</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideArraysForIsNotEmtpy")
    void isNotEmtpy_variousInputs(Object[] array, boolean expected, String description) {
        // when
        boolean result = OptionHelper.isNotEmtpy(array);
        // then
        assertEquals(expected, result, description);
    }
}
