package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TransformTest {

    /* -----------------------------------------------------------
     * Tests for escapeTags(String)
     * ----------------------------------------------------------- */

    @Test
    public void escapeTagsString_nullInput_returnsNull() {
        assertNull(Transform.escapeTags((String) null));
    }

    @Test
    public void escapeTagsString_emptyInput_returnsEmpty() {
        assertEquals("", Transform.escapeTags(""));
    }

    @Test
    public void escapeTagsString_withoutUnsafeChars_returnsSameString() {
        String source = "plain text 1234";
        String result = Transform.escapeTags(source);
        // The method returns the original reference when no changes are needed
        assertSame(source, result);
    }

    @Test
    public void escapeTagsString_withAllSpecialXmlChars_areEscaped() {
        String source = "&<>'\"";
        // Expected: &amp; &lt; &gt; &#39; &quot;
        String expected = "&amp;&lt;&gt;&#39;&quot;";
        assertEquals(expected, Transform.escapeTags(source));
    }

    @Test
    public void escapeTagsString_withControlChars_areReplacedWithReplacementChar() {
        // Include a few control characters below 0x20 (except \t \n \r which are allowed)
        String source = "\u0001\u0002A\u0003";
        // Each illegal control char becomes the Unicode replacement character \uFFFD
        String expected = "\uFFFD\uFFFDA\uFFFD";
        assertEquals(expected, Transform.escapeTags(source));
    }

    @Test
    public void escapeTagsString_mixedContent_areAllHandled() {
        // Mix allowed whitespace, unsafe XML chars and illegal control chars
        String source = "\tLine1\n<value>&\"'\u0007</value>\r";
        // Expected transformation:
        // \t and \n and \r stay, < becomes &lt;, > becomes &gt;, & becomes &amp;
        // " becomes &quot;, ' becomes &#39;, \u0007 becomes \uFFFD
        String expected = "\tLine1\n&lt;value&gt;&amp;&quot;&#39;\uFFFD&lt;/value&gt;\r";
        assertEquals(expected, Transform.escapeTags(source));
    }

    /* -----------------------------------------------------------
     * Tests for escapeTags(StringBuffer)
     * ----------------------------------------------------------- */

    @Test
    public void escapeTagsStringBuffer_nullInput_throwsNPE() {
        // The method does not guard against null, so a NPE is expected.
        try {
            Transform.escapeTags((StringBuffer) null);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // pass
        }
    }

    @Test
    public void escapeTagsStringBuffer_simpleEscaping() {
        StringBuffer buf = new StringBuffer("<tag attr='value'>&</tag>");
        // Expected: &lt;tag attr=&#39;value&#39;&gt;&amp;&lt;/tag&gt;
        String expected = "&lt;tag attr=&#39;value&#39;&gt;&amp;&lt;/tag&gt;";
        String result = Transform.escapeTags(buf);
        assertEquals(expected, result);
    }

    @Test
    public void escapeTagsStringBuffer_withControlChars_andAllowedWhitespace() {
        StringBuffer buf = new StringBuffer("\u0000\t\n\r\u0003\"&<>'");
        // \u0000 and \u0003 become replacement char, others are escaped/kept
        String expected = "\uFFFD\t\n\r\uFFFD&quot;&amp;&lt;&gt;&#39;";
        String result = Transform.escapeTags(buf);
        assertEquals(expected, result);
    }

    @Test
    public void escapeTagsStringBuffer_multipleReplacementsDoNotSkip() {
        // Build a string where each replacement changes length to verify loop handling
        StringBuffer buf = new StringBuffer("&&<<>>''\"\"");
        // After escaping: &amp;&amp;&lt;&lt;&gt;&gt;&#39;&#39;&quot;&quot;
        String expected = "&amp;&amp;&lt;&lt;&gt;&gt;&#39;&#39;&quot;&quot;";
        String result = Transform.escapeTags(buf);
        assertEquals(expected, result);
    }

    /* -----------------------------------------------------------
     * Tests for appendEscapingCDATA(StringBuilder, String)
     * ----------------------------------------------------------- */

    private static final String CDATA_EMBEDED_END = "]]>]]&gt;<![CDATA[";

    @Test
    public void appendEscapingCDATA_nullString_doesNotModifyOutput() {
        StringBuilder out = new StringBuilder("prefix");
        Transform.appendEscapingCDATA(out, null);
        assertEquals("prefix", out.toString());
    }

    @Test
    public void appendEscapingCDATA_stringWithoutCdataEnd_isAppendedAsIs() {
        StringBuilder out = new StringBuilder("start-");
        String input = "no CDATA here";
        Transform.appendEscapingCDATA(out, input);
        assertEquals("start-no CDATA here", out.toString());
    }

    @Test
    public void appendEscapingCDATA_stringWithSingleCdataEnd_isEscapedProperly() {
        StringBuilder out = new StringBuilder();
        String input = "before]]>after";
        Transform.appendEscapingCDATA(out, input);
        // Expected: "before" + CDATA_EMBEDED_END + "after"
        assertEquals("before" + CDATA_EMBEDED_END + "after", out.toString());
    }

    @Test
    public void appendEscapingCDATA_stringWithMultipleCdataEnds_areAllEscaped() {
        StringBuilder out = new StringBuilder();
        String input = "a]]>b]]>c";
        Transform.appendEscapingCDATA(out, input);
        // a + EMBD + b + EMBD + c
        String expected = "a" + CDATA_EMBEDED_END + "b" + CDATA_EMBEDED_END + "c";
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_cdataEndAtStart_andEnd_areHandled() {
        StringBuilder out = new StringBuilder("X");
        String input = "]]>middle]]>";
        Transform.appendEscapingCDATA(out, input);
        // "X" + "" + EMBD + "middle" + EMBD + ""
        String expected = "X" + CDATA_EMBEDED_END + "middle" + CDATA_EMBEDED_END;
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_consecutiveCdataEnds_areProcessedIndividually() {
        StringBuilder out = new StringBuilder();
        String input = "]]>]]>]]>";
        Transform.appendEscapingCDATA(out, input);
        // three consecutive ends => three embeddings, no extra characters
        String expected = CDATA_EMBEDED_END + CDATA_EMBEDED_END + CDATA_EMBEDED_END;
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_complexMix_withExistingContent() {
        StringBuilder out = new StringBuilder("PRE-");
        String input = "first]]>second]]>third]]>last";
        Transform.appendEscapingCDATA(out, input);
        String expected = "PRE-" +
                "first" + CDATA_EMBEDED_END +
                "second" + CDATA_EMBEDED_END +
                "third" + CDATA_EMBEDED_END +
                "last";
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_stringEndingWithCdataEnd_appendsNothingAfterLastEmbedding() {
        StringBuilder out = new StringBuilder();
        String input = "endsWith]]>";
        Transform.appendEscapingCDATA(out, input);
        String expected = "endsWith" + CDATA_EMBEDED_END;
        assertEquals(expected, out.toString());
    }

    @Test
    public void escapeTags_andAppendEscapingCDATA_combination() {
        // Verify that a string first escaped for XML and then placed inside CDATA behaves as expected
        String raw = "value & <tag> \"quotes\" ]]>";
        String escaped = Transform.escapeTags(raw);
        // escaped should have &amp; &lt; &gt; &quot; and the illegal control chars (none here)
        assertEquals("value &amp; &lt;tag&gt; &quot;quotes&quot; ]]>", escaped);

        StringBuilder sb = new StringBuilder();
        Transform.appendEscapingCDATA(sb, escaped);
        // The CDATA_END inside the original raw is still present after escapeTags,
        // so appendEscapingCDATA must replace it.
        String expected = "value &amp; &lt;tag&gt; &quot;quotes&quot; " + CDATA_EMBEDED_END;
        assertEquals(expected, sb.toString());
    }
}
