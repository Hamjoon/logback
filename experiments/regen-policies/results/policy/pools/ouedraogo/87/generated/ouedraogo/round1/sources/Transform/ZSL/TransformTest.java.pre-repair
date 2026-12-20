package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TransformTest {

    /* --------------------------------------------------------------------- *
     *  Tests for escapeTags(String)                                         *
     * --------------------------------------------------------------------- */

    @Test
    public void escapeTagsString_NullInput_ReturnsNull() {
        assertNull(Transform.escapeTags(null));
    }

    @Test
    public void escapeTagsString_EmptyInput_ReturnsSameInstance() {
        String empty = "";
        String result = Transform.escapeTags(empty);
        // The method returns the original reference when there is nothing to escape
        assertSame(empty, result);
    }

    @Test
    public void escapeTagsString_NoUnsafeChars_ReturnsSameInstance() {
        String safe = "Hello World 123! €";
        String result = Transform.escapeTags(safe);
        assertSame(safe, result);
    }

    @Test
    public void escapeTagsString_WithSpecialXmlChars_EscapedCorrectly() {
        String raw = "5 < 6 && 7 > 3 \"quote\" 'single' & ampersand";
        String expected = "5 &lt; 6 &amp;&amp; 7 &gt; 3 &quot;quote&quot; &#39;single&#39; &amp; ampersand";
        String result = Transform.escapeTags(raw);
        assertEquals(expected, result);
    }

    @Test
    public void escapeTagsString_WithControlChars_ReplacedByObjectReplacementChar() {
        // \u0001, \u0002 are disallowed control chars, while \t, \n, \r are allowed
        String raw = "\u0001Hello\u0002\t\n\rWorld";
        String expected = "\uFFFDHello\uFFFD\t\n\rWorld";
        String result = Transform.escapeTags(raw);
        assertEquals(expected, result);
    }

    @Test
    public void escapeTagsString_MixedContent_EscapesAllNeeded() {
        String raw = "Start\u0003<&\"'>\u0004End";
        // \u0003 and \u0004 become replacement char
        String expected = "\uFFFDStart\uFFFD&lt;&amp;&quot;&#39;&gt;\uFFFDEnd";
        String result = Transform.escapeTags(raw);
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for escapeTags(StringBuffer)                                   *
     * --------------------------------------------------------------------- */

    @Test
    public void escapeTagsStringBuffer_BasicEscaping() {
        StringBuffer buf = new StringBuffer("a<b>c&d\"e'f");
        String expected = "a&lt;b&gt;c&amp;d&quot;e&#39;f";
        String result = Transform.escapeTags(buf);
        assertEquals(expected, result);
        // The original buffer should have been mutated to the same escaped string
        assertEquals(expected, buf.toString());
    }

    @Test
    public void escapeTagsStringBuffer_ControlCharsHandling() {
        StringBuffer buf = new StringBuffer("\u0000\t\u0008\n\r\u001F");
        // \u0000, \u0008, \u001F are replaced; tab, newline, carriage return stay
        String expected = "\uFFFD\t\uFFFD\n\r\uFFFD";
        String result = Transform.escapeTags(buf);
        assertEquals(expected, result);
    }

    @Test
    public void escapeTagsStringBuffer_NoChangesWhenSafe() {
        StringBuffer buf = new StringBuffer("SafeString123_é");
        String expected = "SafeString123_é";
        String result = Transform.escapeTags(buf);
        assertEquals(expected, result);
        // Ensure buffer content unchanged
        assertEquals(expected, buf.toString());
    }

    @Test
    public void escapeTagsStringBuffer_MultipleReplacementsMaintainIndex() {
        // Verify that after a replacement the loop continues correctly
        StringBuffer buf = new StringBuffer("<>&\"'");
        String expected = "&lt;&gt;&amp;&quot;&#39;";
        String result = Transform.escapeTags(buf);
        assertEquals(expected, result);
    }

    /* --------------------------------------------------------------------- *
     *  Tests for appendEscapingCDATA(StringBuilder, String)                 *
     * --------------------------------------------------------------------- */

    @Test
    public void appendEscapingCDATA_NullString_NoChange() {
        StringBuilder out = new StringBuilder("prefix");
        Transform.appendEscapingCDATA(out, null);
        assertEquals("prefix", out.toString());
    }

    @Test
    public void appendEscapingCDATA_NoCdataEnd_AppendedAsIs() {
        StringBuilder out = new StringBuilder();
        String input = "Hello world without CDATA end";
        Transform.appendEscapingCDATA(out, input);
        assertEquals(input, out.toString());
    }

    @Test
    public void appendEscapingCDATA_SingleCdataEnd_EmbeddedEndInserted() {
        StringBuilder out = new StringBuilder();
        String input = "before]]>after";
        Transform.appendEscapingCDATA(out, input);
        // Expected: before + CDATA_EMBEDED_END + after
        String expected = "before" + Transform.CDATA_EMBEDED_END + "after";
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_MultipleCdataEnds_AllHandled() {
        StringBuilder out = new StringBuilder();
        String input = "a]]>b]]>c";
        Transform.appendEscapingCDATA(out, input);
        String expected = "a" + Transform.CDATA_EMBEDED_END + "b" + Transform.CDATA_EMBEDED_END + "c";
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_CdataEndAtStringStartAndEnd() {
        StringBuilder out = new StringBuilder();
        String input = "]]>middle]]>";
        Transform.appendEscapingCDATA(out, input);
        // start CDATA_END -> prepend empty then embedded, then "middle", then embedded, then empty
        String expected = Transform.CDATA_EMBEDED_END + "middle" + Transform.CDATA_EMBEDED_END;
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_ConsecutiveCdataEnds() {
        StringBuilder out = new StringBuilder();
        String input = "first]]>]]>last";
        Transform.appendEscapingCDATA(out, input);
        // Two consecutive CDATA_ENDs produce two embedded endings with no characters between
        String expected = "first" + Transform.CDATA_EMBEDED_END + Transform.CDATA_EMBEDED_END + "last";
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_ExistingContent_AppendedAfterProcessing() {
        StringBuilder out = new StringBuilder("START:");
        String input = "x]]>y";
        Transform.appendEscapingCDATA(out, input);
        String expected = "START:" + "x" + Transform.CDATA_EMBEDED_END + "y";
        assertEquals(expected, out.toString());
    }

    /* --------------------------------------------------------------------- *
     *  Additional integration style test: escapeTags(String) uses the      *
     *  buffer overload internally – ensure behaviour matches.              *
     * --------------------------------------------------------------------- */

    @Test
    public void escapeTagsString_DelegatesToBuffer_ConsistencyCheck() {
        String raw = "a<b>&c\"d'e\u0001";
        String expected = "a&lt;b&gt;&amp;c&quot;d&#39;e\uFFFD";

        // Direct call
        String viaString = Transform.escapeTags(raw);

        // Simulate buffer path manually
        StringBuffer buf = new StringBuffer(raw);
        String viaBuffer = Transform.escapeTags(buf);

        assertEquals(expected, viaString);
        assertEquals(expected, viaBuffer);
        // Ensure both paths give identical result
        assertEquals(viaString, viaBuffer);
    }
}
