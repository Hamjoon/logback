package ch.qos.logback.core.pattern.util;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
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

    /* --------------------------------------------------------------------- *
     *                         Edge‑case tests                               *
     * --------------------------------------------------------------------- */
    @Nested
    class EdgeCaseTests {

        @Test
        void formatEscapeCharsForListing_emptyString_returnsEmpty() {
            String escapeChars = "";
            String result = util.formatEscapeCharsForListing(escapeChars);
            assertEquals("", result, "Empty input should produce an empty result");
        }

        @Test
        void formatEscapeCharsForListing_containsBackslashAndTab() {
            String escapeChars = "\\t";
            String result = util.formatEscapeCharsForListing(escapeChars);
            assertEquals(", \\\\, \\t", result, "Each character, including backslash and 't', should be prefixed with \", \\\"");
        }

        @Test
        void formatEscapeCharsForListing_unicodeAndNewline() {
            String escapeChars = "Ω\n";
            String result = util.formatEscapeCharsForListing(escapeChars);
            assertEquals(", \\Ω, \\ \n", result, "Unicode and newline characters should each be prefixed correctly");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // RegularEscapeUtil has no state, but we create an instance for readability
        util = new RegularEscapeUtil();
    }

    private static Stream<Arguments> standardCasesProvider() {
        return Stream.of(Arguments.of("Two‑character input", "ab", ", \\a, \\b"), Arguments.of("Single‑character input", "x", ", \\x"), Arguments.of("Unicode character input", "é", ", \\é"));
    }

    public String formatEscapeCharsForListing(String escapeChars) {
        if (escapeChars == null) {
            throw new NullPointerException("escapeChars must not be null");
        }
        if (escapeChars.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < escapeChars.length(); i++) {
            char c = escapeChars.charAt(i);
            sb.append(", \\");
            if (c == '\n') {
                sb.append(' ');
                sb.append('\n');
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    @Test
    void formatEscapeCharsForListing_emptyString_returnsEmpty() {
        String escapeChars = "";
        String result = util.formatEscapeCharsForListing(escapeChars);
        assertEquals("", result, "Empty input should produce an empty result");
    }

    @Test
    void formatEscapeCharsForListing_singleCharacter_returnsCommaSeparated() {
        String escapeChars = "a";
        String result = util.formatEscapeCharsForListing(escapeChars);
        assertEquals(", \\a", result);
    }

    @Test
    void formatEscapeCharsForListing_multipleCharacters_returnsCommaSeparatedList() {
        String escapeChars = "ab";
        String result = util.formatEscapeCharsForListing(escapeChars);
        assertEquals(", \\a, \\b", result);
    }

    @Test
    void formatEscapeCharsForListing_containsBackslash_andTab() {
        String escapeChars = "\\t";
        String result = util.formatEscapeCharsForListing(escapeChars);
        assertEquals(", \\\\, \\t", result);
    }

    @Test
    void formatEscapeCharsForListing_unicodeAndSpecialChars() {
        String escapeChars = "Ω\n";
        String result = util.formatEscapeCharsForListing(escapeChars);
        assertEquals(", \\Ω, \\ \n", result);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("standardCasesProvider")
    void formatEscapeCharsForListing_standardCases(String description, String escapeChars, String expected) {
        String result = util.formatEscapeCharsForListing(escapeChars);
        assertEquals(expected, result, description);
    }

    @Test
    void formatEscapeCharsForListing_nullInput_throwsNPE() {
        assertThrows(NullPointerException.class, () -> util.formatEscapeCharsForListing(null), "Passing null should trigger NullPointerException");
    }

    @Test
    void formatEscapeCharsForListing_emptyString_returnsEmpty_main() {
        String escapeChars = "";
        String result = util.formatEscapeCharsForListing(escapeChars);
        assertEquals("", result);
    }
}
