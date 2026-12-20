package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TransformTest {

    /* -------------------------------------------------
     * Tests for escapeTags(String)
     * ------------------------------------------------- */

    @Test
    public void testEscapeTagsString_NullAndEmptyAndSafe() {
        // null input must be returned unchanged
        assertNull(Transform.escapeTags((String) null));

        // empty string must be returned unchanged
        assertEquals("", Transform.escapeTags(""));

        // string without any unsafe XML characters must be returned unchanged
        String safe = "Hello World 123 _-+=/\\";
        assertSame(safe, Transform.escapeTags(safe));
    }

    @Test
    public void testEscapeTagsString_UnsafeCharacters() {
        // characters that need to be escaped
        String input = "&<>'\"";
        String expected = "&amp;&lt;&gt;&#39;&quot;";
        assertEquals(expected, Transform.escapeTags(input));

        // mix of safe and unsafe characters
        String mixed = "A&B<C>D\"E'F\t\n\rG";
        String mixedExpected = "A&amp;B&lt;C&gt;D&quot;E&#39;F\t\n\rG";
        assertEquals(mixedExpected, Transform.escapeTags(mixed));

        // control character (U+0001) must be replaced with the Unicode replacement character
        String control = "A" + "\u0001" + "B";
        String controlExpected = "A\uFFFD" + "B";
        assertEquals(controlExpected, Transform.escapeTags(control));
    }

    /* -------------------------------------------------
     * Tests for escapeTags(StringBuffer)
     * ------------------------------------------------- */

    @Test
    public void testEscapeTagsStringBuffer_MultipleReplacements() {
        StringBuffer buf = new StringBuffer("&&<<>>''\"\"");
        // Expected after escaping:
        // & -> &amp; (twice)
        // < -> &lt; (twice)
        // > -> &gt; (twice)
        // ' -> &#39; (twice)
        // " -> &quot; (twice)
        String expected = "&amp;&amp;&lt;&lt;&gt;&gt;&#39;&#39;&quot;&quot;";
        assertEquals(expected, Transform.escapeTags(buf));
        // also verify that the original buffer has been mutated accordingly
        assertEquals(expected, buf.toString());
    }

    @Test
    public void testEscapeTagsStringBuffer_ControlCharsAndWhitespaces() {
        // Include allowed whitespace characters and disallowed control chars
        StringBuffer buf = new StringBuffer("\u0002\u0003\t\n\rABC");
        // \u0002 and \u0003 become replacement char, others stay
        String expected = "\uFFFD\uFFFD\t\n\rABC";
        assertEquals(expected, Transform.escapeTags(buf));
        assertEquals(expected, buf.toString());
    }

    /* -------------------------------------------------
     * Tests for appendEscapingCDATA(StringBuilder, String)
     * ------------------------------------------------- */

    @Test
    public void testAppendEscapingCDATA_NullInput() {
        StringBuilder out = new StringBuilder("prefix");
        Transform.appendEscapingCDATA(out, null);
        // No change expected
        assertEquals("prefix", out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_NoCdataEnd() {
        StringBuilder out = new StringBuilder("start-");
        String input = "this has no CDATA end marker";
        Transform.appendEscapingCDATA(out, input);
        assertEquals("start-" + input, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_SingleCdataEnd() {
        StringBuilder out = new StringBuilder();
        String input = "before]]>after";
        // Expected: before + CDATA_EMBEDED_END + after
        String expected = "before" + "]]>]]&gt;<![CDATA[" + "after";
        Transform.appendEscapingCDATA(out, input);
        assertEquals(expected, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_MultipleCdataEnds() {
        StringBuilder out = new StringBuilder();
        String input = "a]]>b]]>c";
        // Replace each occurrence with the embedded end sequence
        String embedded = "]]>]]&gt;<![CDATA[";
        String expected = "a" + embedded + "b" + embedded + "c";
        Transform.appendEscapingCDATA(out, input);
        assertEquals(expected, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_CdataEndAtStringBoundaries() {
        StringBuilder out = new StringBuilder();
        // CDATA end at the very beginning and very end
        String input = "]]>middle]]>";
        String embedded = "]]>]]&gt;<![CDATA[";
        String expected = embedded + "middle" + embedded;
        Transform.appendEscapingCDATA(out, input);
        assertEquals(expected, out.toString());
    }
}
