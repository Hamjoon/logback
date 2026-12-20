package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;

// No Mockito usage, but kept per template
@ExtendWith(MockitoExtension.class)
class OptionHelper_isNullOrEmpty_Test {

    /**
     * Provides a stream of arguments: each argument consists of the input string
     * and the expected boolean result from {@code isNullOrEmpty}.
     */
    private static Stream<Arguments> stringProvider() {
        return Stream.of(// null – must be true
        Arguments.of(null, true), // empty – true
        Arguments.of("", true), // only ASCII whitespace – true
        Arguments.of(" \t\n\r", true), // only spaces with Unicode EM SPACE (U+2003) – false because trim() does not remove it
        Arguments.of("\u2003\u2003", false), // visible characters only – false
        Arguments.of("a", false), // visible characters surrounded by whitespace – false
        Arguments.of("  abc  ", false), // whitespace + non‑breaking space (U+00A0) – false (trim does not remove NBSP)
        Arguments.of("\u00A0", false));
    }

    @Test
    @DisplayName("isNullOrEmpty should return true for null")
    void shouldReturnTrueWhenStringIsNull() {
        // given
        String input = null;
        // when
        boolean result = OptionHelper.isNullOrEmpty(input);
        // then
        assertTrue(result, "null input must be considered null or empty");
    }

    @Test
    @DisplayName("isNullOrEmpty should return true for empty string")
    void shouldReturnTrueWhenStringIsEmpty() {
        // given
        String input = "";
        // when
        boolean result = OptionHelper.isNullOrEmpty(input);
        // then
        assertTrue(result, "empty string must be considered null or empty");
    }

    @Test
    @DisplayName("isNullOrEmpty should return true for string containing only whitespace")
    void shouldReturnTrueWhenStringIsOnlyWhitespace() {
        // given
        String input = "   \t\n  ";
        // when
        boolean result = OptionHelper.isNullOrEmpty(input);
        // then
        assertTrue(result, "string with only whitespace must be considered null or empty");
    }

    @Test
    @DisplayName("isNullOrEmpty should return false for non‑empty string")
    void shouldReturnFalseWhenStringHasContent() {
        // given
        String input = "logback";
        // when
        boolean result = OptionHelper.isNullOrEmpty(input);
        // then
        assertFalse(result, "non‑empty string must not be considered null or empty");
    }

    @Test
    @DisplayName("isNullOrEmpty should return false for string with leading/trailing whitespace but actual content")
    void shouldReturnFalseWhenStringHasContentWithWhitespace() {
        // given
        String input = "   logback   ";
        // when
        boolean result = OptionHelper.isNullOrEmpty(input);
        // then
        assertFalse(result, "string with actual content (even with surrounding whitespace) must not be considered null or empty");
    }

    @ParameterizedTest(name = "isNullOrEmpty({0}) => {1}")
    @MethodSource("stringProvider")
    @DisplayName("isNullOrEmpty should correctly evaluate a variety of inputs")
    void shouldEvaluateVariousInputsCorrectly(String input, boolean expected) {
        // when
        boolean actual = OptionHelper.isNullOrEmpty(input);
        // then
        assertEquals(expected, actual, () -> String.format("Expected isNullOrEmpty(%s) to be %s", input == null ? "null" : "'" + input + "'", expected));
    }
}
