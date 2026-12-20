package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TransformTest {

    /* -------------------------------------------------
     * Tests for escapeTags(String)
     * ------------------------------------------------- */

    @Test
    public void escapeTags_String_NullOrEmptyOrSafe_ReturnsUnchanged() {
        // null
        assertNull(Transform.escapeTags((String) null));

        // empty
        String empty = "";
        assertSame(empty, Transform.escapeTags(empty));

        // safe string (no characters needing escaping)
        String safe = "Hello World 123";
        assertSame(safe, Transform.escapeTags(safe));

        // string with only allowed whitespace control chars (tab, newline, carriage return)
        String whitespace = "\tHello\nWorld\r!";
        assertSame(whitespace, Transform.escapeTags(whitespace));
    }

    @Test
    public void escapeTags_String_UnsafeCharacters_AreEscapedCorrectly() {
        String input = "A&B <C> \"D\" 'E' \u0001\u0002";
        // Expected:
        // & -> &amp;
        // < -> &lt;
        // > -> &gt;
        // " -> &quot;
        // ' -> &#39;
        // control chars \u0001 and \u0002 -> \uFFFD (replacement character)
        String expected = "A&amp;B &lt;C&gt; &quot;D&quot; &#39;E&#39; \uFFFD\uFFFD";

        String result = Transform.escapeTags(input);
        assertEquals(expected, result);
    }

    /* -------------------------------------------------
     * Tests for escapeTags(StringBuffer)
     * ------------------------------------------------- */

    @Test
    public void escapeTags_StringBuffer_MutatesAndReturnsCorrectString() {
        StringBuffer buf = new StringBuffer("x<y>&z\"'w\u0003");
        // Expected after escaping:
        // < -> &lt;
        // & -> &amp;
        // " -> &quot;
        // ' -> &#39;
        // \u0003 -> \uFFFD
        String expected = "x&lt;y&gt;&amp;z&quot;&#39;w\uFFFD";

        String result = Transform.escapeTags(buf);
        assertEquals(expected, result);
        // The buffer itself should have been mutated to the same content
        assertEquals(expected, buf.toString());
    }

    @Test
    public void escapeTags_StringBuffer_AllowedControlCharsArePreserved() {
        StringBuffer buf = new StringBuffer("\tLine1\nLine2\rEnd");
        String result = Transform.escapeTags(buf);
        // No changes expected
        assertEquals("\tLine1\nLine2\rEnd", result);
        assertEquals("\tLine1\nLine2\rEnd", buf.toString());
    }

    @Test
    public void escapeTags_StringBuffer_UnallowedControlCharsAreReplaced() {
        // Include a range of disallowed control characters
        StringBuilder sb = new StringBuilder();
        for (char c = 0x00; c <= 0x1F; c++) {
            sb.append(c);
        }
        StringBuffer buf = new StringBuffer(sb.toString());

        String result = Transform.escapeTags(buf);

        // Build expected string: allowed chars are \t (0x09), \n (0x0A), \r (0x0D)
        StringBuilder expectedBuilder = new StringBuilder();
        for (char c = 0x00; c <= 0x1F; c++) {
            if (c == '\t' || c == '\n' || c == '\r') {
                expectedBuilder.append(c);
            } else {
                expectedBuilder.append('\uFFFD');
            }
        }
        assertEquals(expectedBuilder.toString(), result);
        assertEquals(expectedBuilder.toString(), buf.toString());
    }

    /* -------------------------------------------------
     * Tests for appendEscapingCDATA(StringBuilder, String)
     * ------------------------------------------------- */

    @Test
    public void appendEscapingCDATA_NullString_NoChange() {
        StringBuilder out = new StringBuilder("prefix");
        Transform.appendEscapingCDATA(out, null);
        assertEquals("prefix", out.toString());
    }

    @Test
    public void appendEscapingCDATA_NoCDEnd_AppendsUnchanged() {
        StringBuilder out = new StringBuilder();
        String input = "plain text without CDATA end";
        Transform.appendEscapingCDATA(out, input);
        assertEquals(input, out.toString());
    }

    @Test
    public void appendEscapingCDATA_SingleCDEnd_IsEscaped() {
        StringBuilder out = new StringBuilder();
        String input = "before]]>after";
        Transform.appendEscapingCDATA(out, input);
        // Expected: before + CDATA_EMBEDED_END + after
        String expected = "before" + Transform.CDATA_EMBEDED_END + "after";
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_MultipleCDEnds_AreAllEscaped() {
        StringBuilder out = new StringBuilder();
        String input = "a]]>b]]>c";
        Transform.appendEscapingCDATA(out, input);
        String expected = "a" + Transform.CDATA_EMBEDED_END +
                          "b" + Transform.CDATA_EMBEDED_END +
                          "c";
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_CDEndAtStringEnd_HandlesGracefully() {
        StringBuilder out = new StringBuilder();
        String input = "endsWithCDEnd]]>";
        Transform.appendEscapingCDATA(out, input);
        String expected = "endsWithCDEnd" + Transform.CDATA_EMBEDED_END;
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_ConsecutiveCDEnds_ProperlyEscaped() {
        StringBuilder out = new StringBuilder();
        String input = "x]]>]]>y";
        Transform.appendEscapingCDATA(out, input);
        String expected = "x" + Transform.CDATA_EMBEDED_END +
                          Transform.CDATA_EMBEDED_END +
                          "y";
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_ExistingContent_AppendedAfterEscaping() {
        StringBuilder out = new StringBuilder("START-");
        String input = "mid]]>end";
        Transform.appendEscapingCDATA(out, input);
        String expected = "START-mid" + Transform.CDATA_EMBEDED_END + "end";
        assertEquals(expected, out.toString());
    }
}
