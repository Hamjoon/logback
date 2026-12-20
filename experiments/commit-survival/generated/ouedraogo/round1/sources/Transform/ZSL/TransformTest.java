package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TransformTest {

    // ----------------------------------------------------------------------
    // Helper constants mirroring the private ones in Transform (used only in tests)
    // ----------------------------------------------------------------------
    private static final String CDATA_END = "]]>";
    private static final String CDATA_PSEUDO_END = "]]&gt;";
    private static final String CDATA_START = "<![CDATA[";
    private static final String CDATA_EMBEDED_END = CDATA_END + CDATA_PSEUDO_END + CDATA_START;
    // ----------------------------------------------------------------------


    // ----------------------------------------------------------------------
    // Tests for escapeTags(String)
    // ----------------------------------------------------------------------
    @Test
    public void escapeTags_nullOrEmpty() {
        // null input should be returned as null
        assertNull(Transform.escapeTags((String) null));

        // empty string should be returned unchanged (same instance)
        String empty = "";
        assertSame(empty, Transform.escapeTags(empty));
    }

    @Test
    public void escapeTags_noUnsafeCharacters() {
        String input = "Hello World! 123";
        // No unsafe XML chars, the original reference must be returned
        assertSame(input, Transform.escapeTags(input));
    }

    @Test
    public void escapeTags_basicReplacements() {
        String input = "a<b>c&d\"e'f";
        String expected = "a&lt;b&gt;c&amp;d&quot;e&#39;f";
        assertEquals(expected, Transform.escapeTags(input));
    }

    @Test
    public void escapeTags_controlCharactersAreReplaced() {
        // \u0001, \u0002 and \u0003 are illegal XML chars and must become \uFFFD.
        // Tab, LF and CR are allowed and must stay unchanged.
        String input = "\u0001\u0002\t\n\r\u0003";
        String expected = "\uFFFD\uFFFD\t\n\r\uFFFD";
        assertEquals(expected, Transform.escapeTags(input));
    }

    @Test
    public void escapeTags_mixedContent() {
        // Mix of allowed control chars, illegal control chars and characters needing escaping
        String input = "\t\u0005<test>&\"'"; // tab allowed, \u0005 illegal, then tags/quotes
        String expected = "\t\uFFFD&lt;test&gt;&amp;&quot;&#39;";
        assertEquals(expected, Transform.escapeTags(input));
    }

    // ----------------------------------------------------------------------
    // Tests for escapeTags(StringBuffer)
    // ----------------------------------------------------------------------
    @Test
    public void escapeTagsStringBuffer_simple() {
        StringBuffer sb = new StringBuffer("a<b>&c\"d'e");
        String expected = "a&lt;b&gt;&amp;c&quot;d&#39;e";
        assertEquals(expected, Transform.escapeTags(sb));
        // The original StringBuffer must have been mutated to the same result
        assertEquals(expected, sb.toString());
    }

    @Test
    public void escapeTagsStringBuffer_multipleReplacementsAndShifts() {
        StringBuffer sb = new StringBuffer("<>&\"'");
        String expected = "&lt;&gt;&amp;&quot;&#39;";
        assertEquals(expected, Transform.escapeTags(sb));
        assertEquals(expected, sb.toString());
    }

    @Test
    public void escapeTagsStringBuffer_controlChars() {
        StringBuffer sb = new StringBuffer("\u0000\u0007\u0009\u000A\u000D\u001F");
        // \u0000, \u0007, \u001F are illegal -> \uFFFD
        // \u0009 (tab), \u000A (LF), \u000D (CR) are allowed
        String expected = "\uFFFD\uFFFD\t\n\r\uFFFD";
        assertEquals(expected, Transform.escapeTags(sb));
        assertEquals(expected, sb.toString());
    }

    // ----------------------------------------------------------------------
    // Tests for appendEscapingCDATA(StringBuilder, String)
    // ----------------------------------------------------------------------
    @Test
    public void appendEscapingCDATA_nullString() {
        StringBuilder out = new StringBuilder("initial");
        Transform.appendEscapingCDATA(out, null);
        assertEquals("initial", out.toString());
    }

    @Test
    public void appendEscapingCDATA_noCdataEnd() {
        StringBuilder out = new StringBuilder();
        Transform.appendEscapingCDATA(out, "plain text without CDATA end");
        assertEquals("plain text without CDATA end", out.toString());
    }

    @Test
    public void appendEscapingCDATA_singleCdataEnd() {
        StringBuilder out = new StringBuilder();
        Transform.appendEscapingCDATA(out, "abc]]>def");
        String expected = "abc" + CDATA_EMBEDED_END + "def";
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_multipleCdataEnds() {
        StringBuilder out = new StringBuilder();
        Transform.appendEscapingCDATA(out, "x]]>y]]>z");
        String expected = "x" + CDATA_EMBEDED_END + "y" + CDATA_EMBEDED_END + "z";
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_cdataEndAtStringEnd() {
        StringBuilder out = new StringBuilder();
        Transform.appendEscapingCDATA(out, "foo]]>");
        String expected = "foo" + CDATA_EMBEDED_END;
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_consecutiveCdataEnds() {
        StringBuilder out = new StringBuilder();
        Transform.appendEscapingCDATA(out, "a]]>]]>b");
        // First end after 'a', second end immediately after the first embedded block
        String expected = "a" + CDATA_EMBEDED_END + "" + CDATA_EMBEDED_END + "b";
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_complexScenario() {
        StringBuilder out = new StringBuilder();
        String input = "start]]>mid1]]>mid2]]>end";
        // Expected: start + EMBEDDED + mid1 + EMBEDDED + mid2 + EMBEDDED + end
        String expected = "start" + CDATA_EMBEDED_END
                + "mid1" + CDATA_EMBEDED_END
                + "mid2" + CDATA_EMBEDED_END
                + "end";
        Transform.appendEscapingCDATA(out, input);
        assertEquals(expected, out.toString());
    }

    // ----------------------------------------------------------------------
    // Additional sanity checks using Hamcrest matchers for readability
    // ----------------------------------------------------------------------
    @Test
    public void escapeTags_hamcrestMatcherExample() {
        String input = "5 < 6 && 7 > 2";
        String transformed = Transform.escapeTags(input);
        assertThat(transformed, allOf(
                containsString("&lt;"),
                containsString("&gt;"),
                containsString("&amp;")
        ));
        assertThat(transformed, not(containsString("<")));
        assertThat(transformed, not(containsString(">")));
        assertThat(transformed, not(containsString("&")));
    }
}
