package ch.qos.logback.core.pattern.util;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class RegularEscapeUtil_formatEscapeCharsForListing_Test {

    private RegularEscapeUtil util;

    @BeforeEach
    void setupBeforeEach() {
        // The class under test has no state, but we instantiate it for clarity
        util = new RegularEscapeUtil();
    }

    /**
     * Supplies the test data for {@link #formatEscapeCharsForListing_variousInputs}.
     * The expected strings are written exactly as they should appear after the method execution.
     */
    private static Stream<Arguments> provideEscapeCharCases() {
        return Stream.of(// Empty string – loop never executes, result should be empty
        Arguments.of("", ""), // Single ordinary character
        Arguments.of("n", ", \\n"), // Two different characters
        Arguments.of("ab", ", \\a, \\b"), // A single backslash – needs to be escaped in the literal
        Arguments.of("\\", ", \\\\"), // A comma character (special because it is also the separator)
        Arguments.of(",", ", \\\\,"), // A space character
        Arguments.of(" ", ", \\\\ "), // Duplicate characters – each occurrence is listed
        Arguments.of("aa", ", \\a, \\a"), // Newline character – the method appends a backslash followed by the newline
        Arguments.of("\n", ", \\\n"), // Tab character – backslash followed by a tab
        Arguments.of("\t", ", \\	"), // Non‑ASCII Unicode character
        Arguments.of("Ω", ", \\Ω"), // Backslash followed by 'n' (two separate characters)
        Arguments.of("\\n", ", \\\\, \\n"), // Mixed characters: letter, backslash, letter
        Arguments.of("a\\b", ", \\a, \\\\, \\b"));
    }

    @Test
    void formatEscapeCharsForListing_emptyString_returnsEmpty() {
        String result = util.formatEscapeCharsForListing("");
        assertEquals("", result, "An empty input should produce an empty output");
    }

    @Test
    void formatEscapeCharsForListing_singleCharacter() {
        String result = util.formatEscapeCharsForListing("x");
        assertEquals(", \\x", result, "Single character should be prefixed with \", \\\\\"");
    }

    @Test
    void formatEscapeCharsForListing_multipleCharacters() {
        String result = util.formatEscapeCharsForListing("abc");
        assertEquals(", \\a, \\b, \\c", result, "Each character should be listed with a leading comma and space");
    }

    @Test
    void formatEscapeCharsForListing_containsBackslash() {
        // Input string consisting of a single backslash character
        String result = util.formatEscapeCharsForListing("\\");
        // The backslash itself needs to be escaped in the expected string literal
        assertEquals(", \\\\", result, "Backslash character should be represented as \", \\\\\" in the output");
    }

    @Test
    void formatEscapeCharsForListing_mixedSpecialCharacters() {
        String input = "a\\t";
        String result = util.formatEscapeCharsForListing(input);
        // Expected: ", \\a, \\\\, \\t"
        assertEquals(", \\a, \\\\, \\t", result, "Mixed characters including backslash should be listed correctly");
    }

    /**
     * Parameterized test that covers the majority of valid inputs.
     * Each argument consists of the input string and the expected formatted result.
     */
    @ParameterizedTest(name = "[{index}] input=\"{0}\" → expected=\"{1}\"")
    @MethodSource("provideEscapeCharCases")
    void formatEscapeCharsForListing_variousInputs(String input, String expected) {
        String result = util.formatEscapeCharsForListing(input);
        assertEquals(expected, result, () -> "Formatting failed for input: \"" + input + "\"");
    }

    /**
     * Verifies that a {@code null} argument triggers a {@link NullPointerException},
     * because the implementation dereferences the argument without a null‑check.
     */
    @Test
    void formatEscapeCharsForListing_nullInput_throwsNPE() {
        assertThrows(NullPointerException.class, () -> util.formatEscapeCharsForListing(null), "Passing null should result in NullPointerException");
    }
}
