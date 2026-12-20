package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TransformTest {

    /* --------------------------------------------------------------------- */
    /*  Tests for Transform.escapeTags(String)                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEscapeTagsString_ReturnsSameReferenceWhenNoEscapingNeeded() {
        // null input
        assertNull(Transform.escapeTags(null));

        // empty string
        String empty = "";
        assertSame(empty, Transform.escapeTags(empty));

        // safe string (no unsafe XML chars, only allowed control chars)
        String safe = "Hello World\t\n\r";
        assertSame(safe, Transform.escapeTags(safe));
    }

    @Test
    public void testEscapeTagsString_EscapesAllSpecialChars() {
        String input = "a&b<c>d\"e'f";
        String expected = "a&amp;b&lt;c&gt;d&quot;e&#39;f";
        String actual = Transform.escapeTags(input);
        assertEquals(expected, actual);
    }

    @Test
    public void testEscapeTagsString_ReplacesControlChars() {
        // \u0001 and \u0002 are disallowed control characters.
        String input = "\u0001\u0002\t\n\r";
        String expected = "\uFFFD\uFFFD\t\n\r";
        assertEquals(expected, Transform.escapeTags(input));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for Transform.escapeTags(StringBuffer)                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEscapeTagsStringBuffer_EscapesAllSpecialChars() {
        StringBuffer buf = new StringBuffer("a&b<c>d\"e'f");
        String expected = "a&amp;b&lt;c&gt;d&quot;e&#39;f";
        String result = Transform.escapeTags(buf);
        assertEquals(expected, result);
    }

    @Test
    public void testEscapeTagsStringBuffer_ReplacesControlChars() {
        StringBuffer buf = new StringBuffer("\u0003\u0004\t\n\r");
        String expected = "\uFFFD\uFFFD\t\n\r";
        assertEquals(expected, Transform.escapeTags(buf));
    }

    @Test
    public void testEscapeTagsStringBuffer_MultipleReplacementsAndLengthChange() {
        // Mix of characters that cause length increase and decrease.
        StringBuffer buf = new StringBuffer("x&y<z>'\"\\u0005");
        // Note: the literal backslash-u sequence is NOT a control character; we add it explicitly.
        buf.append('\u0005'); // disallowed control char
        String expected = "x&amp;y&lt;z&gt;&#39;&quot;\uFFFD";
        assertEquals(expected, Transform.escapeTags(buf));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for Transform.appendEscapingCDATA(StringBuilder, String)       */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAppendEscapingCDATA_NullString() {
        StringBuilder out = new StringBuilder("prefix");
        Transform.appendEscapingCDATA(out, null);
        assertEquals("prefix", out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_NoCdataEnd() {
        StringBuilder out = new StringBuilder();
        String input = "no special sequence here";
        Transform.appendEscapingCDATA(out, input);
        assertEquals(input, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_SingleCdataEnd() {
        StringBuilder out = new StringBuilder();
        String input = "abc]]>def";
        Transform.appendEscapingCDATA(out, input);
        String expected = "abc" + Transform.CDATA_EMBEDED_END + "def";
        assertEquals(expected, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_MultipleCdataEnds() {
        StringBuilder out = new StringBuilder();
        String input = "a]]>b]]>c";
        Transform.appendEscapingCDATA(out, input);
        String expected = "a" + Transform.CDATA_EMBEDED_END +
                          "b" + Transform.CDATA_EMBEDED_END + "c";
        assertEquals(expected, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_EndAtStringEnd() {
        StringBuilder out = new StringBuilder();
        String input = "xyz]]>";
        Transform.appendEscapingCDATA(out, input);
        String expected = "xyz" + Transform.CDATA_EMBEDED_END;
        assertEquals(expected, out.toString());
    }

    @Test(expected = NullPointerException.class)
    public void testAppendEscapingCDATA_NullOutputThrowsNPE() {
        // Passing a null StringBuilder should cause a NPE.
        Transform.appendEscapingCDATA(null, "any");
    }

    /* --------------------------------------------------------------------- */
    /*  Additional sanity checks (optional)                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEscapeTagsString_AlreadyEscapedRemainsUnchanged() {
        String input = "already &amp; escaped";
        // The pattern looks for raw '&' '<' '>' etc. The already escaped '&' is safe.
        assertSame(input, Transform.escapeTags(input));
    }
}
