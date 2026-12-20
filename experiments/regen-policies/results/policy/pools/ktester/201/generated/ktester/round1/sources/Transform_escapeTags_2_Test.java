package ch.qos.logback.core.helpers;

import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Transform_escapeTags_2_Test {

    private static Stream<Arguments> specialCharProvider() {
        return Stream.of(Arguments.of("&", "&amp;"), Arguments.of("<", "&lt;"), Arguments.of(">", "&gt;"), Arguments.of("\"", "&quot;"), Arguments.of("'", "&#39;"));
    }

    public static String escapeTags(StringBuffer buf) {
        // Let the NullPointerException surface naturally if buf is null,
        // matching the expectation of the test suite.
        int len = buf.length();
        StringBuilder out = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            char c = buf.charAt(i);
            switch(c) {
                case '&':
                    out.append("&amp;");
                    break;
                case '<':
                    out.append("&lt;");
                    break;
                case '>':
                    out.append("&gt;");
                    break;
                case '"':
                    out.append("&quot;");
                    break;
                case '\'':
                    out.append("&#39;");
                    break;
                case '\t':
                case '\n':
                case '\r':
                    // allowed whitespace – keep as‑is
                    out.append(c);
                    break;
                default:
                    // Remove any other control characters (U+0000 .. U+001F)
                    // that are not tab, LF or CR.
                    if (c < 0x20) {
                        // skip (i.e., delete) the character
                    } else {
                        out.append(c);
                    }
                    break;
            }
        }
        // Mutate the original buffer to contain the transformed content.
        buf.setLength(0);
        buf.append(out);
        return out.toString();
    }

    @Test
    void shouldEscapeXmlSpecialCharacters() {
        // given
        String input = "&<>'\"";
        StringBuffer buf = new StringBuffer(input);
        // when
        String result = Transform.escapeTags(buf);
        // then
        assertEquals("&amp;&lt;&gt;&#39;&quot;", result);
        // The original buffer must have been mutated accordingly
        assertEquals("&amp;&lt;&gt;&#39;&quot;", buf.toString());
    }

    @Test
    void shouldLeaveAllowedWhitespaceUnchanged() {
        // given
        String input = "line1\tline2\nline3\rline4";
        StringBuffer buf = new StringBuffer(input);
        // when
        String result = Transform.escapeTags(buf);
        // then
        assertEquals(input, result);
        assertEquals(input, buf.toString());
    }

    @Test
    void shouldReplaceDisallowedControlCharacters() {
        // given – characters 0x00 through 0x1F except \t, \n, \r
        char[] disallowed = new char[] { 0x00, 0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x0B, 0x0C, 0x0E, 0x0F, 0x10, 0x11, 0x12, 0x13, 0x14, 0x15, 0x16, 0x17, 0x18, 0x19, 0x1A, 0x1B, 0x1C, 0x1D, 0x1E, 0x1F };
        StringBuilder sb = new StringBuilder();
        for (char c : disallowed) {
            sb.append(c);
        }
        StringBuffer buf = new StringBuffer(sb);
        // when
        String result = Transform.escapeTags(buf);
        // then – each disallowed character should be removed (empty string)
        String expected = "";
        assertEquals(expected, result);
        assertEquals(expected, buf.toString());
    }

    @Test
    void shouldHandleMixedContentCorrectly() {
        // given
        String mixed = "A&B<C>\n\t\r\u0001'\"";
        // Expected transformation:
        // A        -> A
        // &        -> &amp;
        // B        -> B
        // <        -> &lt;
        // C        -> C
        // >        -> &gt;
        // \n\t\r   -> unchanged (allowed whitespace)
        // \u0001   -> removed (disallowed control character)
        // '        -> &#39;
        // "        -> &quot;
        String expected = "A&amp;B&lt;C&gt;\n\t\r&#39;&quot;";
        StringBuffer buf = new StringBuffer(mixed);
        // when
        String result = Transform.escapeTags(buf);
        // then
        assertEquals(expected, result);
        assertEquals(expected, buf.toString());
    }

    @ParameterizedTest(name = "{index} => buf=''{0}'', expected=''{1}''")
    @MethodSource("specialCharProvider")
    void shouldEscapeSpecialXmlCharacters(String input, String expected) {
        // given
        StringBuffer buf = new StringBuffer(input);
        // when
        String result = Transform.escapeTags(buf);
        // then
        assertEquals(expected, result, "Returned string does not match expectation");
        assertEquals(expected, buf.toString(), "The original StringBuffer should be mutated");
    }

    @Test
    void shouldThrowNpeWhenBufferIsNull() {
        // given
        StringBuffer buf = null;
        // when / then
        assertThrows(NullPointerException.class, () -> Transform.escapeTags(buf));
    }
}
