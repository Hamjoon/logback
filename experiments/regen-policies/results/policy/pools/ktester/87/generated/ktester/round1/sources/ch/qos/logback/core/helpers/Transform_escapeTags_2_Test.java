package ch.qos.logback.core.helpers;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;

class Transform_escapeTags_2_Test {

    private static Stream<Arguments> provideDisallowedControlCharCases() {
        // Helper to build replacement char string
        final String REPLACEMENT = "\uFFFD";
        // Case 1: only disallowed control chars
        String case1Input = "\u0000\u0001\u001F";
        String case1Expected = REPLACEMENT + REPLACEMENT + REPLACEMENT;
        // Case 2: mixed allowed and disallowed control chars
        // Input: 0x00, 'A', 0x02, 'B', 0x1F
        String case2Input = "\u0000A\u0002B\u001F";
        String case2Expected = REPLACEMENT + "A" + REPLACEMENT + "B" + REPLACEMENT;
        return Stream.of(Arguments.of("All disallowed control characters should become replacement chars", case1Input, case1Expected), Arguments.of("Mixed allowed and disallowed control characters", case2Input, case2Expected));
    }

    /**
     * Verify that XML‑significant characters are correctly escaped.
     */
    @Test
    void shouldEscapeXmlSpecialCharacters() {
        String input = "&<>\"'";
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        // Expected replacements according to the implementation
        String expected = "&amp;&lt;&gt;&quot;&#39;";
        assertEquals(expected, result);
        // The original buffer should have been mutated to the same escaped string
        assertEquals(expected, buf.toString());
    }

    /**
     * Verify that allowed whitespace characters (tab, newline, carriage return)
     * are left untouched.
     */
    @Test
    void shouldLeaveAllowedWhitespaceUnchanged() {
        String input = "Line1\tLine2\nLine3\rEnd";
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        assertEquals(input, result);
        assertEquals(input, buf.toString());
    }

    /**
     * Verify that control characters below U+0020 (except the allowed ones)
     * are replaced with the Unicode replacement character (U+FFFD).
     */
    @Test
    void shouldReplaceDisallowedControlCharacters() {
        // Build a string containing characters 0x00 through 0x1F, excluding \t,\n,\r
        StringBuilder sb = new StringBuilder();
        for (char c = 0; c < 0x20; c++) {
            if (c == '\t' || c == '\n' || c == '\r') {
                sb.append(c);
            } else {
                sb.append(c);
            }
        }
        String input = sb.toString();
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        // Build the expected string: allowed whitespace stays, others become (U+FFFD)
        StringBuilder expectedBuilder = new StringBuilder();
        for (char c = 0; c < 0x20; c++) {
            if (c == '\t' || c == '\n' || c == '\r') {
                expectedBuilder.append(c);
            } else {
                expectedBuilder.append('\uFFFD');
            }
        }
        String expected = expectedBuilder.toString();
        assertEquals(expected, result);
        assertEquals(expected, buf.toString());
    }

    /**
     * Verify that a string containing no characters that need escaping is returned unchanged.
     */
    @Test
    void shouldReturnUnchangedWhenNoEscapingNeeded() {
        String input = "Plain text with numbers 12345 and symbols #$%!";
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        assertEquals(input, result);
        assertEquals(input, buf.toString());
    }

    @Test
    void testEscapeTags_NoSpecialChars() {
        String input = "Hello World";
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        assertEquals(input, result, "String without special characters should be unchanged");
        assertEquals(input, buf.toString(), "Original buffer must be mutated to the same value");
    }

    @Test
    void testEscapeTags_Ampersand() {
        String input = "a & b";
        String expected = "a &amp; b";
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        assertEquals(expected, result);
        assertEquals(expected, buf.toString());
    }

    @Test
    void testEscapeTags_LessThanGreaterThan() {
        String input = "<tag>value</tag>";
        String expected = "&lt;tag&gt;value&lt;/tag&gt;";
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        assertEquals(expected, result);
        assertEquals(expected, buf.toString());
    }

    @Test
    void testEscapeTags_Quotes() {
        String input = "\"quote'\"";
        String expected = "&quot;quote&#39;&quot;";
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        assertEquals(expected, result);
        assertEquals(expected, buf.toString());
    }

    @Test
    void testEscapeTags_AllowedControlChars() {
        String input = "line1\tline2\nline3\rend";
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        assertEquals(input, result, "Allowed control characters must remain unchanged");
        assertEquals(input, buf.toString());
    }

    @Test
    void testEscapeTags_EmptyBuffer() {
        String input = "";
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        assertEquals("", result);
        assertEquals("", buf.toString());
    }

    @Test
    void testEscapeTags_MultipleSpecialChars() {
        String input = "&&<<>>\"'";
        String expected = "&amp;&amp;&lt;&lt;&gt;&gt;&quot;&#39;";
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        assertEquals(expected, result);
        assertEquals(expected, buf.toString());
    }

    @Test
    void testEscapeTags_ReplacementsAreNotReEscaped() {
        String input = "&";
        String expected = "&amp;";
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        assertEquals(expected, result);
        assertEquals(expected, buf.toString());
    }

    @Test
    void testEscapeTags_LargeInput() {
        // Input mixes all categories: allowed control chars, disallowed control chars,
        // and characters that need escaping.
        String input = "A&B<C>D\"E'F\n\t\r\u0001\u0002";
        String expected = "A&amp;B&lt;C&gt;D&quot;E&#39;F\n\t\r\uFFFD\uFFFD";
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        assertEquals(expected, result);
        assertEquals(expected, buf.toString());
    }

    @Test
    void testEscapeTags_NullBuffer() {
        assertThrows(NullPointerException.class, () -> Transform.escapeTags((StringBuffer) null), "Passing a null StringBuffer should throw NullPointerException");
    }

    /**
     * Disallowed control characters must be replaced with the Unicode replacement
     * character (U+FFFD). This parameterized test covers several mixed scenarios.
     */
    @ParameterizedTest(name = "[{index}] input: {0}")
    @MethodSource("provideDisallowedControlCharCases")
    void testEscapeTags_DisallowedControlChars(String description, String input, String expected) {
        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        assertEquals(expected, result, description);
        assertEquals(expected, buf.toString(), description);
    }
}
