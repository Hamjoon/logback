package ch.qos.logback.core.util;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class OptionHelper_isEmpty_Test {

    /**
     * Supplies the test data for {@link #testIsEmpty(String, boolean)}.
     *
     * <p>The data mirrors the JSON test cases, including edge‑case Unicode
     * characters and a very long string to ensure the method does not perform
     * any hidden trimming or length checks.</p>
     */
    static Stream<Arguments> provideIsEmptyCases() {
        // A long string (10 000 characters) – still non‑empty.
        StringBuilder longBuilder = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            longBuilder.append('a');
        }
        String longString = longBuilder.toString();
        return Stream.of(// Null and empty literal – should be true.
        arguments(null, true), arguments("", true), // Whitespace variants – should be false (not trimmed).
        arguments(" ", false), arguments("\t", false), arguments("\n", false), arguments("\r\n", false), // non‑breaking space
        arguments("\u00A0", false), // zero‑width space
        arguments("\u200B", false), arguments("   ", false), // Literal text "null" – not the same as a null reference.
        arguments("null", false), // Regular non‑empty strings.
        arguments("a", false), arguments("logback", false), arguments("nonEmpty", false), // Very long non‑empty string.
        arguments(longString, false));
    }

    @Test
    @DisplayName("isEmpty should return true for null input")
    void testIsEmpty_Null() {
        assertTrue(OptionHelper.isEmpty(null), "OptionHelper.isEmpty(null) should be true");
    }

    @Test
    @DisplayName("isEmpty should return true for empty string")
    void testIsEmpty_EmptyString() {
        assertTrue(OptionHelper.isEmpty(""), "OptionHelper.isEmpty(\"\") should be true");
    }

    @Test
    @DisplayName("isEmpty should return false for a non‑empty string")
    void testIsEmpty_NonEmptyString() {
        assertFalse(OptionHelper.isEmpty("a"), "OptionHelper.isEmpty(\"a\") should be false");
        assertFalse(OptionHelper.isEmpty("logback"), "OptionHelper.isEmpty(\"logback\") should be false");
    }

    @Test
    @DisplayName("isEmpty should return false for a string containing only whitespace")
    void testIsEmpty_WhitespaceString() {
        assertFalse(OptionHelper.isEmpty(" "), "OptionHelper.isEmpty(\" \") should be false");
        assertFalse(OptionHelper.isEmpty("\t\n"), "OptionHelper.isEmpty(\"\\t\\n\") should be false");
    }

    /**
     * Parameterised test that covers every case described in the JSON test
     * specification. Each {@link Arguments} element contains the input string,
     * the expected boolean result and a short description (used only for readability).
     */
    @ParameterizedTest(name = "{index} => input=''{0}'', expected={1}")
    @MethodSource("provideIsEmptyCases")
    @DisplayName("OptionHelper.isEmpty(String) – various inputs")
    void testIsEmpty(String input, boolean expected) {
        assertEquals(expected, OptionHelper.isEmpty(input), () -> "OptionHelper.isEmpty(\"" + input + "\") should be " + expected);
    }
}
