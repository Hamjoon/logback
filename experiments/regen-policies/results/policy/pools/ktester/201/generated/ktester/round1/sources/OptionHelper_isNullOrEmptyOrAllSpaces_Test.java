package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

// No mocks are needed but kept for consistency with the template
@ExtendWith(MockitoExtension.class)
class OptionHelper_isNullOrEmptyOrAllSpaces_Test {

    /**
     * Provides a stream of arguments: input string, expected boolean result,
     * and a short description used in the assertion message.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> whitespaceEdgeCases() {
        return Stream.of(// true cases (trim removes the character)
        org.junit.jupiter.params.provider.Arguments.of("\t\n  ", true, "String with tab, newline and spaces should be true"), org.junit.jupiter.params.provider.Arguments.of("\r", true, "Carriage return only should be true"), org.junit.jupiter.params.provider.Arguments.of("\f", true, "Form feed only should be true"), org.junit.jupiter.params.provider.Arguments.of("\u000B", true, "Vertical tab only should be true"), // false cases (character not removed by trim)
        org.junit.jupiter.params.provider.Arguments.of("\u00A0", false, "Non‑breaking space (U+00A0) is not trimmed, should be false"), org.junit.jupiter.params.provider.Arguments.of("\u2000", false, "EN QUAD (U+2000) is not trimmed, should be false"), org.junit.jupiter.params.provider.Arguments.of("\u200B", false, "ZERO WIDTH SPACE (U+200B) is not trimmed, should be false"), org.junit.jupiter.params.provider.Arguments.of(" \u00A0 ", false, "String with regular spaces and a non‑breaking space should be false"));
    }

    @Test
    void shouldReturnTrueWhenStringIsNull() {
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(null), "null should be considered null/empty/all‑spaces");
    }

    @Test
    void shouldReturnTrueWhenStringIsEmpty() {
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(""), "empty string should be considered null/empty/all‑spaces");
    }

    @Test
    void shouldReturnTrueWhenStringContainsOnlySpaces() {
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("   "), "string with only spaces should be considered null/empty/all‑spaces");
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("\t\n\r "), "string with only whitespace characters should be considered null/empty/all‑spaces");
    }

    @ParameterizedTest
    @ValueSource(strings = { "a", " abc ", "null", "0", "false", "   a   " })
    void shouldReturnFalseForNonEmptyNonSpaceStrings(String candidate) {
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces(candidate), () -> "String \"" + candidate + "\" should NOT be considered null/empty/all‑spaces");
    }

    @Test
    void isEmptyMethodDelegatesToIsNullOrEmptyOrAllSpaces() {
        // isEmpty is a public static wrapper around isNullOrEmptyOrAllSpaces
        assertTrue(OptionHelper.isEmpty("   "));
        assertFalse(OptionHelper.isEmpty("x"));
    }

    @ParameterizedTest(name = "[{index}] \"{0}\" → {1}")
    @MethodSource("whitespaceEdgeCases")
    void shouldRespectTrimBehaviorForVariousUnicodeWhitespace(String input, boolean expected, String description) {
        assertEquals(expected, OptionHelper.isNullOrEmptyOrAllSpaces(input), description);
    }
}
