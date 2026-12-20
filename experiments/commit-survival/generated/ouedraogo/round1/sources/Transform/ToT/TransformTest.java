package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TransformTest {

    /* -------------------------------------------------------------
     *  Tests for escapeTags(String)
     * ------------------------------------------------------------- */

    @Test
    public void escapeTags_String_NullInput() {
        assertNull(Transform.escapeTags((String) null));
    }

    @Test
    public void escapeTags_String_EmptyInput() {
        assertEquals("", Transform.escapeTags(""));
    }

    @Test
    public void escapeTags_String_NoUnsafeChars() {
        String src = "Hello, World! 123";
        assertSame(src, Transform.escapeTags(src));
    }

    @Test
    public void escapeTags_String_OnlyAllowedWhitespace() {
        String src = "\tHello\nWorld\r";
        // allowed whitespace characters are not escaped
        assertSame(src, Transform.escapeTags(src));
    }

    @Test
    public void escapeTags_String_ContainsUnsafeXmlChars() {
        String src = "a<b>c&d\"e'f\u0001g";
        // Expected transformations:
        // '<' -> &lt;
        // '>' -> &gt;
        // '&' -> &amp;
        // '"' -> &quot;
        // '\'' -> &#39;
        // '\u0001' (control char) -> \uFFFD
        String expected = "a&lt;b&gt;c&amp;d&quot;e&#39;"+'\uFFFD'+"g";
        assertEquals(expected, Transform.escapeTags(src));
    }

    @Test
    public void escapeTags_String_MultipleReplacementsAndLengthChanges() {
        // This string forces the internal loop to handle index shifts caused by replacements
        String src = "<&><\"'>\u0002";
        // Breakdown:
        // '<' -> &lt;
        // '&' -> &amp;
        // '>' -> &gt;
        // '<' -> &lt;
        // '"' -> &quot;
        // '\'' -> &#39;
        // '>' -> &gt;
        // '\u0002' -> \uFFFD
        String expected = "&lt;&amp;&gt;&lt;&quot;&#39;&gt;\uFFFD";
        assertEquals(expected, Transform.escapeTags(src));
    }

    /* -------------------------------------------------------------
     *  Tests for escapeTags(StringBuffer)
     * ------------------------------------------------------------- */

    @Test
    public void escapeTags_StringBuffer_NullInputIsNotApplicable() {
        // The API does not accept null; this test simply confirms that a null
        // argument throws NullPointerException (the natural Java behaviour).
        try {
            Transform.escapeTags((StringBuffer) null);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // ok
        }
    }

    @Test
    public void escapeTags_StringBuffer_NoUnsafeChars() {
        StringBuffer buf = new StringBuffer("PlainText123");
        String result = Transform.escapeTags(buf);
        assertEquals("PlainText123", result);
        // Ensure the original buffer content is unchanged
        assertEquals("PlainText123", buf.toString());
    }

    @Test
    public void escapeTags_StringBuffer_AllUnsafeChars() {
        StringBuffer buf = new StringBuffer("<&>\"'\u0003");
        // Expected: &lt;&amp;&gt;&quot;&#39;\uFFFD
        String expected = "&lt;&amp;&gt;&quot;&#39;\uFFFD";
        String result = Transform.escapeTags(buf);
        assertEquals(expected, result);
        // The buffer itself should now contain the escaped version
        assertEquals(expected, buf.toString());
    }

    @Test
    public void escapeTags_StringBuffer_MixedContentWithAllowedWhitespace() {
        StringBuffer buf = new StringBuffer("\tLine1\nLine2\r<test>&\"'</test>");
        // Expected transformation only for the XML‑unsafe characters
        String expected = "\tLine1\nLine2\r&lt;test&gt;&amp;&quot;&#39;&lt;/test&gt;";
        String result = Transform.escapeTags(buf);
        assertEquals(expected, result);
        assertEquals(expected, buf.toString());
    }

    @Test
    public void escapeTags_StringBuffer_ControlCharsReplaced() {
        // Build a buffer with a range of control characters (0x00‑0x1F) except allowed ones
        StringBuilder sb = new StringBuilder();
        for (char c = 0x00; c < 0x20; c++) {
            if (c == '\t' || c == '\n' || c == '\r') {
                sb.append(c); // allowed, should stay unchanged
            } else {
                sb.append(c);
            }
        }
        StringBuffer buf = new StringBuffer(sb);
        String result = Transform.escapeTags(buf);
        // Verify that each disallowed control char became the replacement character
        for (int i = 0; i < result.length(); i++) {
            char ch = result.charAt(i);
            char original = sb.charAt(i);
            if (original == '\t' || original == '\n' || original == '\r') {
                assertEquals(original, ch);
            } else {
                assertEquals('\uFFFD', ch);
            }
        }
    }

    /* -------------------------------------------------------------
     *  Tests for appendEscapingCDATA(StringBuilder, String)
     * ------------------------------------------------------------- */

    @Test
    public void appendEscapingCDATA_NullString() {
        StringBuilder out = new StringBuilder("prefix");
        Transform.appendEscapingCDATA(out, null);
        assertEquals("prefix", out.toString());
    }

    @Test
    public void appendEscapingCDATA_EmptyString() {
        StringBuilder out = new StringBuilder();
        Transform.appendEscapingCDATA(out, "");
        assertEquals("", out.toString());
    }

    @Test
    public void appendEscapingCDATA_NoCdataEnd() {
        StringBuilder out = new StringBuilder();
        Transform.appendEscapingCDATA(out, "regular text without cdata end");
        assertEquals("regular text without cdata end", out.toString());
    }

    @Test
    public void appendEscapingCDATA_SingleCdataEnd() {
        StringBuilder out = new StringBuilder();
        String input = "before]]>after";
        Transform.appendEscapingCDATA(out, input);
        // Expected: "before" + CDATA_EMBEDED_END + "after"
        String expected = "before" + "]]>" + "]]&gt;" + "<![CDATA[" + "after";
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_MultipleCdataEnds() {
        StringBuilder out = new StringBuilder();
        String input = "a]]>b]]>c";
        Transform.appendEscapingCDATA(out, input);
        // each occurrence should be replaced with the embedded sequence
        String embedded = "]]>" + "]]&gt;" + "<![CDATA[";
        String expected = "a" + embedded + "b" + embedded + "c";
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_CdataEndAtStartAndEnd() {
        StringBuilder out = new StringBuilder();
        String input = "]]>middle]]>";
        Transform.appendEscapingCDATA(out, input);
        String embedded = "]]>" + "]]&gt;" + "<![CDATA[";
        String expected = embedded + "middle" + embedded;
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_ConsecutiveCdataEnds() {
        StringBuilder out = new StringBuilder();
        String input = "start]]>]]>end";
        Transform.appendEscapingCDATA(out, input);
        String embedded = "]]>" + "]]&gt;" + "<![CDATA[";
        // The method treats each occurrence separately; after the first replacement,
        // start points to the character after the first "]]>", so the second "]]>"
        // is also replaced.
        String expected = "start" + embedded + embedded + "end";
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_ExistingContentInBuilder() {
        StringBuilder out = new StringBuilder("PRE");
        Transform.appendEscapingCDATA(out, "X]]>Y");
        String expected = "PREX" + "]]>" + "]]&gt;" + "<![CDATA[" + "Y";
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_InputOnlyCdataEnd() {
        StringBuilder out = new StringBuilder();
        Transform.appendEscapingCDATA(out, "]]>");
        String expected = "]]>" + "]]&gt;" + "<![CDATA[";
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_LongStringWithNoCdataEnd() {
        StringBuilder out = new StringBuilder();
        StringBuilder longInput = new StringBuilder();
        for (int i = 0; i < 5000; i++) {
            longInput.append("abc");
        }
        Transform.appendEscapingCDATA(out, longInput.toString());
        assertEquals(longInput.toString(), out.toString());
    }
}
