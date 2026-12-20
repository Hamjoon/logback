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
class OptionHelper_isNullOrEmpty_Test {

    /**
     * Supplies the test data for {@link #test_isNullOrEmpty(String, boolean, String)}.
     *
     * The data mirrors the JSON test cases, including edge‑cases with Unicode
     * whitespace that {@code String.trim()} does **not** remove.
     *
     * @return a stream of arguments (input string, expected result, description)
     */
    private static Stream<Arguments> provideIsNullOrEmptyCases() {
        return Stream.of(// Null reference
        Arguments.of(null, true, "Null reference should be considered null or empty."), // Empty literal
        Arguments.of("", true, "Empty string literal should be considered null or empty."), // Only ASCII spaces
        Arguments.of("   ", true, "String containing only ASCII space characters should be trimmed to length 0."), // Tab, newline, carriage‑return and spaces
        Arguments.of("\t\n\r   ", true, "String with only whitespace characters (tab, newline, carriage return, spaces) should be trimmed to length 0."), // Non‑whitespace surrounded by spaces
        Arguments.of("  abc  ", false, "String with non‑whitespace characters surrounded by spaces should not be considered empty."), // Simple non‑empty string
        Arguments.of("abc", false, "Simple non‑empty string without surrounding whitespace."), // Internal whitespace but with characters
        Arguments.of("a b", false, "String containing internal whitespace but at least one non‑whitespace character."), // Non‑breaking space (U+00A0) – not trimmed
        Arguments.of("\u00A0", false, "Non‑breaking space (U+00A0) is not removed by String.trim(), so the method should return false."), // Unicode EM SPACE (U+2003) – not trimmed
        Arguments.of("\u2003", false, "Unicode EM SPACE (U+2003) is not trimmed by String.trim(), therefore the string is not considered empty."));
    }

    /**
     * Helper to produce a readable representation of the test input for assertion
     * messages.  It replaces control characters with their escaped forms.
     *
     * @param s the original string (may be {@code null})
     * @return a printable description
     */
    private static String formatForMessage(String s) {
        if (s == null) {
            return "null";
        }
        // Replace line‑breaks and tabs with escaped literals for readability
        return s.replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }

    @Test
    @DisplayName("null argument should be considered null or empty")
    void whenStringIsNull_thenTrue() {
        // Cast null to String to avoid ambiguity with the Object[] overload
        assertTrue(OptionHelper.isNullOrEmpty((String) null), "Expected true for a null argument");
    }

    @Test
    @DisplayName("empty string should be considered null or empty")
    void whenStringIsEmpty_thenTrue() {
        assertTrue(OptionHelper.isNullOrEmpty(""), "Expected true for an empty string");
    }

    @Test
    @DisplayName("string containing only whitespace should be considered null or empty")
    void whenStringIsOnlyWhitespace_thenTrue() {
        assertTrue(OptionHelper.isNullOrEmpty("   "), "Expected true for a string with only spaces");
        assertTrue(OptionHelper.isNullOrEmpty("\t\n\r"), "Expected true for a string with only tab/line‑break characters");
    }

    @Test
    @DisplayName("non‑empty string should not be considered null or empty")
    void whenStringHasContent_thenFalse() {
        assertFalse(OptionHelper.isNullOrEmpty("a"), "Expected false for a single non‑space character");
        assertFalse(OptionHelper.isNullOrEmpty("  a  "), "Expected false for a string with leading/trailing spaces but containing a non‑space character");
        assertFalse(OptionHelper.isNullOrEmpty("text"), "Expected false for a regular non‑empty string");
    }

    @Test
    @DisplayName("string with whitespace and a non‑whitespace character should not be considered null or empty")
    void whenStringHasMixedWhitespace_thenFalse() {
        assertFalse(OptionHelper.isNullOrEmpty(" \t\nx"), "Expected false when a non‑space character is present despite surrounding whitespace");
    }

    /**
     * Parameterized test that covers every case defined in the JSON
     * {@code test_isNullOrEmpty} group.
     *
     * @param input       the string to pass to {@link OptionHelper#isNullOrEmpty(String)}
     * @param expected    the expected boolean result
     * @param description a short description of the scenario (used in the test name)
     */
    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("provideIsNullOrEmptyCases")
    @DisplayName("OptionHelper.isNullOrEmpty(String) – various inputs")
    void test_isNullOrEmpty(String input, boolean expected, String description) {
        // Act
        boolean actual = OptionHelper.isNullOrEmpty(input);
        // Assert
        if (expected) {
            assertTrue(actual, () -> "Expected true for input: " + formatForMessage(input) + " – " + description);
        } else {
            assertFalse(actual, () -> "Expected false for input: " + formatForMessage(input) + " – " + description);
        }
    }
}
