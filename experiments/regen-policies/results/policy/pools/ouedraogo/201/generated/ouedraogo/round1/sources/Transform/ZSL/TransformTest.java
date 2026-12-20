package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TransformTest {

    /* ---------------------------------------------------------------------- */
    /* Tests for escapeTags(String)                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEscapeTagsString_NullAndEmpty() {
        assertNull("null should be returned as null", Transform.escapeTags((String) null));
        assertEquals("empty string should be returned unchanged", "", Transform.escapeTags(""));
    }

    @Test
    public void testEscapeTagsString_NoUnsafeChars() {
        String safe = "Hello World! 1234\t\n\r"; // contains allowed whitespace
        assertSame("String without unsafe chars should be returned unchanged",
                safe, Transform.escapeTags(safe));
    }

    @Test
    public void testEscapeTagsString_StandardReplacements() {
        String input = "A&B<C>D\"E'F";
        // Expected: & -> &amp;, < -> &lt;, > -> &gt;, " -> &quot;, ' -> &#39;
        String expected = "A&amp;B&lt;C&gt;D&quot;E&#39;F";
        assertEquals(expected, Transform.escapeTags(input));
    }

    @Test
    public void testEscapeTagsString_ControlCharactersReplaced() {
        // Include control characters: 0x01, 0x07, and also a safe tab and newline
        String input = "\u0001Hello\u0007\t\nWorld";
        // Control chars should become \uFFFD (replacement character)
        String expected = "\uFFFDHello\uFFFDD\t\nWorld";
        assertEquals(expected, Transform.escapeTags(input));
    }

    @Test
    public void testEscapeTagsString_MixedContent() {
        String input = "Line1\r\nLine2\u0002<&>\"'\u0003End";
        // \r, \n are allowed, \u0002 and \u0003 become \uFFFD
        String expected = "Line1\r\nLine2\uFFFD&lt;&amp;&gt;&quot;&#39;\uFFFDEnd";
        assertEquals(expected, Transform.escapeTags(input));
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for escapeTags(StringBuffer)                                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEscapeTagsStringBuffer_IdenticalToStringVersion() {
        String input = "Mix<&>\"'\u0004";
        String expected = Transform.escapeTags(input);
        StringBuffer buf = new StringBuffer(input);
        String actual = Transform.escapeTags(buf);
        assertEquals(expected, actual);
    }

    @Test
    public void testEscapeTagsStringBuffer_MultipleReplacementsAndControlChars() {
        StringBuilder sb = new StringBuilder();
        sb.append("Start");
        sb.append('\u0000'); // should become \uFFFD
        sb.append("<&>\"'");
        sb.append('\u001F'); // should become \uFFFD
        sb.append("End");
        String input = sb.toString();

        StringBuffer buf = new StringBuffer(input);
        String result = Transform.escapeTags(buf);
        // Build expected manually
        String expected = "Start\uFFFD&lt;&amp;&gt;&quot;&#39;\uFFFDEnd";
        assertEquals(expected, result);
    }

    @Test
    public void testEscapeTagsStringBuffer_AllowedWhitespaceNotEscaped() {
        String input = "\t\n\r"; // only allowed whitespace
        String expected = "\t\n\r";
        assertEquals(expected, Transform.escapeTags(new StringBuffer(input)));
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for appendEscapingCDATA                                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testAppendEscapingCDATA_NullInputDoesNothing() {
        StringBuilder out = new StringBuilder("prefix");
        Transform.appendEscapingCDATA(out, null);
        assertEquals("prefix", out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_NoCdataEnd() {
        StringBuilder out = new StringBuilder();
        String source = "plain text without cdata end";
        Transform.appendEscapingCDATA(out, source);
        assertEquals(source, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_SingleCdataEnd() {
        StringBuilder out = new StringBuilder();
        String source = "before" + Transform.CDATA_END + "after";
        Transform.appendEscapingCDATA(out, source);
        // Expected: before + CDATA_EMBEDED_END + after
        String expected = "before" + Transform.CDATA_EMBEDED_END + "after";
        assertEquals(expected, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_MultipleCdataEnds() {
        StringBuilder out = new StringBuilder();
        String source = "a" + Transform.CDATA_END + "b" + Transform.CDATA_END + "c";
        Transform.appendEscapingCDATA(out, source);
        String expected = "a" + Transform.CDATA_EMBEDED_END + "b" + Transform.CDATA_EMBEDED_END + "c";
        assertEquals(expected, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_CdataEndAtStartAndEnd() {
        StringBuilder out = new StringBuilder();
        String source = Transform.CDATA_END + "middle" + Transform.CDATA_END;
        Transform.appendEscapingCDATA(out, source);
        String expected = Transform.CDATA_EMBEDED_END + "middle" + Transform.CDATA_EMBEDED_END;
        assertEquals(expected, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_ConsecutiveCdataEnds() {
        StringBuilder out = new StringBuilder();
        String source = "x" + Transform.CDATA_END + Transform.CDATA_END + "y";
        Transform.appendEscapingCDATA(out, source);
        // The first end is replaced, then the second end is processed as well.
        String expected = "x" + Transform.CDATA_EMBEDED_END + Transform.CDATA_EMBEDED_END + "y";
        assertEquals(expected, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_EmbeddedComplexString() {
        // Mix normal characters, CDATA_END, and control characters (which should be left untouched)
        StringBuilder out = new StringBuilder();
        String source = "start" + Transform.CDATA_END + "mid" + Transform.CDATA_END + "end";
        Transform.appendEscapingCDATA(out, source);
        String expected = "start" + Transform.CDATA_EMBEDED_END + "mid" + Transform.CDATA_EMBEDED_END + "end";
        assertEquals(expected, out.toString());
    }

    /* ---------------------------------------------------------------------- */
    /* Additional sanity checks                                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEscapeTagsStringBuffer_ModifiesOriginalBuffer() {
        StringBuffer buf = new StringBuffer("<tag>&\"'</tag>");
        Transform.escapeTags(buf);
        // The buffer should now contain the escaped version
        String expected = "&lt;tag&gt;&amp;&quot;&#39;&lt;/tag&gt;";
        assertEquals(expected, buf.toString());
    }

    @Test
    public void testEscapeTagsString_UsesPatternOptimization() {
        // Input without any unsafe XML chars should bypass the loop entirely.
        String safe = "Just a normal sentence.";
        // Spy on the internal pattern is not possible without reflection/mocking,
        // but we can assert that the returned instance is the same (no copy).
        assertSame(safe, Transform.escapeTags(safe));
    }
}
