package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

class Transform_appendEscapingCDATA_Test {

    /**
     * Helper that builds the expected result by replacing every occurrence of the CDATA
     * terminator with the escaped sequence that {@code Transform.appendEscapingCDATA}
     * produces (i.e. "]]>]]><![CDATA[").
     */
    private static String expectedEscaped(String input) {
        if (input == null) {
            return null;
        }
        return input.replace("]]>", "]]>]]><![CDATA[");
    }

    /**
     * Provides normal (non‑exception) test data.
     *
     * Each argument consists of:
     *   - initial content of the StringBuilder (may be empty or a prefix)
     *   - the input string supplied to {@code appendEscapingCDATA}
     *   - the expected final content of the StringBuilder
     */
    private static Stream<Arguments> normalCases() {
        return Stream.of(// Empty string input – builder stays as‑is
        Arguments.of("", "", ""), // Only CDATA marker
        Arguments.of("", "]]>", "]]>]]><![CDATA["), // Three consecutive CDATA markers
        Arguments.of("", "]]>]]>]]>", "]]>]]><![CDATA[>]]>]]><![CDATA[>]]>]]><![CDATA["), // CDATA with surrounding newlines
        Arguments.of("", "Line1\n]]>\r\nLine2", "Line1\n]]>]]><![CDATA[>\r\nLine2"), // Prefilled builder with empty string input
        Arguments.of("prefix-", "", "prefix-"), // Prefilled builder with null input (should leave unchanged)
        Arguments.of("prefix-", null, "prefix-"), // Long string with two CDATA markers
        Arguments.of("", "aaaaaaaaaa]]>bbbbbbbbbb]]>cccccccccc", "aaaaaaaaaa]]>]]><![CDATA[>bbbbbbbbbb]]>]]><![CDATA[>cccccccccc"), // Marker after first character and at end
        Arguments.of("", "a]]>b]]>", "a]]>]]><![CDATA[>b]]>]]><![CDATA[>"), // Unicode characters around CDATA
        Arguments.of("", "😀]]>🚀", "😀]]>]]><![CDATA[>🚀"));
    }

    @Test
    void shouldDoNothingWhenStringIsNull() {
        StringBuilder sb = new StringBuilder("prefix");
        Transform.appendEscapingCDATA(sb, null);
        assertEquals("prefix", sb.toString(), "Output must stay unchanged for null input");
    }

    @Test
    void shouldAppendStringWhenNoCdataEndPresent() {
        String input = "plain text without cdata end";
        StringBuilder sb = new StringBuilder();
        Transform.appendEscapingCDATA(sb, input);
        assertEquals(input, sb.toString());
    }

    @Test
    void shouldEscapeSingleCdataEnd() {
        String input = "abc]]>def";
        StringBuilder sb = new StringBuilder();
        Transform.appendEscapingCDATA(sb, input);
        assertEquals(expectedEscaped(input), sb.toString());
    }

    @Test
    void shouldEscapeMultipleCdataEnds() {
        String input = "first]]>second]]>third";
        StringBuilder sb = new StringBuilder();
        Transform.appendEscapingCDATA(sb, input);
        assertEquals(expectedEscaped(input), sb.toString());
    }

    @Test
    void shouldEscapeCdataEndAtStringStart() {
        String input = "]]>start of string";
        StringBuilder sb = new StringBuilder();
        Transform.appendEscapingCDATA(sb, input);
        assertEquals(expectedEscaped(input), sb.toString());
    }

    @Test
    void shouldEscapeCdataEndAtStringEnd() {
        String input = "end of string]]>";
        StringBuilder sb = new StringBuilder();
        Transform.appendEscapingCDATA(sb, input);
        assertEquals(expectedEscaped(input), sb.toString());
    }

    @Test
    void shouldHandleStringThatEndsWithCdataEndAndNoTrailingChars() {
        String input = "onlycdata]]>";
        StringBuilder sb = new StringBuilder();
        Transform.appendEscapingCDATA(sb, input);
        assertEquals(expectedEscaped(input), sb.toString());
    }

    @Test
    void shouldAppendToExistingStringBuilderContent() {
        StringBuilder sb = new StringBuilder("already there: ");
        String input = "foo]]>bar";
        Transform.appendEscapingCDATA(sb, input);
        String expected = "already there: " + expectedEscaped(input);
        assertEquals(expected, sb.toString());
    }

    @ParameterizedTest(name = "[{index}] init=''{0}'' input=''{1}''")
    @MethodSource("normalCases")
    void shouldHandleVariousScenarios(String initial, String input, String expected) {
        StringBuilder sb = new StringBuilder(initial);
        Transform.appendEscapingCDATA(sb, input);
        assertEquals(expected, sb.toString(), () -> "Failed for initial='" + initial + "', input='" + input + "'");
    }

    /**
     * Tests that a {@code null} {@link StringBuilder} leads to a {@link NullPointerException}.
     */
    @Test
    void shouldThrowNPEWhenOutputBuilderIsNull() {
        StringBuilder sb = null;
        assertThrows(NullPointerException.class, () -> Transform.appendEscapingCDATA(sb, "any text"), "Method should throw NPE when the output StringBuilder is null");
    }
}
