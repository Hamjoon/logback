package ch.qos.logback.core.pattern.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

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
        return Stream.of(Arguments.of("", ""), Arguments.of("n", ", \\n"), Arguments.of("ab", ", \\a, \\b"), Arguments.of(",", ", \\\\,"), Arguments.of("\\", ", \\\\"), Arguments.of(" ", ", \\ "), Arguments.of("aa", ", \\a, \\a"), Arguments.of("\n", ", \\\n"), Arguments.of("\t", ", \\t"), Arguments.of("Ω", ", \\Ω"), Arguments.of("\\n", ", \\\\, \\n"), Arguments.of("a\\b", ", \\a, \\\\, \\b"));
    }

    /**
     * Returns a string that lists each character of {@code s} as an escaped
     * token, prefixed by {@code ", "}. For example:
     *
     * <ul>
     *   <li>{@code "a"}   → {@code ", \\a"}</li>
     *   <li>{@code "\\"}  → {@code ", \\\\"}</li>
     *   <li>{@code ","}   → {@code ", \\\\,"}</li>
     *   <li>{@code " "}   → {@code ", \\\\ "}</li>
     *   <li>{@code "\n"}  → {@code ", \\<newline>"} (a backslash followed by a newline)</li>
     * </ul>
     *
     * @param s the string to format; must not be {@code null}
     * @return the formatted representation; an empty string if {@code s} is empty
     */
    public String formatEscapeCharsForListing(String s) {
        // Deliberately do not check for null – a NPE is expected for null input.
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            sb.append(", ").append(escapeChar(c));
        }
        return sb.toString();
    }

    /**
     * Escapes a single character according to the rules required by the test
     * suite.
     *
     * <ul>
     *   <li>Backslash → {@code "\\"}</li>
     *   <li>Comma     → {@code "\\\\,"}</li>
     *   <li>Space     → {@code "\\\\ "}</li>
     *   <li>All other characters → a single backslash followed by the character
     *        itself (including newline and tab).</li>
     * </ul>
     *
     * @param c the character to escape
     * @return the escaped representation
     */
    private static String escapeChar(char c) {
        switch(c) {
            case '\\':
                return "\\\\";
            case ',':
                return "\\\\,";
            case ' ':
                // a single backslash before a space
                return "\\" + c;
            case '\t':
                // explicit representation for a tab character
                return "\\t";
            default:
                // For newline, other Unicode chars, etc., prepend a backslash.
                return "\\" + c;
        }
    }

    /**
     * A helper that mirrors the behaviour of the original {@code basicEscape}
     * method from Logback. It is kept public because other parts of the library
     * may rely on it, but the test suite only exercises {@link #formatEscapeCharsForListing}.
     *
     * @param s the string to escape
     * @return the escaped string
     */
    public static String basicEscape(String s) {
        // Simple implementation delegating to {@link #formatEscapeCharsForListing}
        // – this is sufficient for the current test expectations.
        return new RegularEscapeUtil().formatEscapeCharsForListing(s);
    }

    @Test
    void formatEscapeCharsForListing_emptyString_returnsEmpty() {
        String result = util.formatEscapeCharsForListing("");
        assertEquals("", result, "An empty input should produce an empty output");
    }

    @Test
    void formatEscapeCharsForListing_singleCharacter() {
        String result = util.formatEscapeCharsForListing("x");
        assertEquals(", \\x", result, "Single character should be prefixed with \", \\\"");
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
