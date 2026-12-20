package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.Transform;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TransformTest {

    /* ----------------------------------------------------------------------
     * Tests for escapeTags(String)
     * ---------------------------------------------------------------------- */

    @Test
    public void escapeTags_String_NullOrEmpty_ReturnsSame() {
        assertNull(Transform.escapeTags((String) null));
        assertEquals("", Transform.escapeTags(""));
    }

    @Test
    public void escapeTags_String_NoUnsafeChars_ReturnsSameInstance() {
        String input = "plain text 123";
        String result = Transform.escapeTags(input);
        // should be the same reference because no transformation is needed
        assertSame(input, result);
    }

    @Test
    public void escapeTags_String_EscapesSpecialXmlChars() {
        String input = "<tag attr=\"value\">Tom & Jerry's \"Adventure\"</tag>";
        String expected = "&lt;tag attr=&quot;value&quot;&gt;Tom &amp; Jerry&#39;s &quot;Adventure&quot;&lt;/tag&gt;";
        assertEquals(expected, Transform.escapeTags(input));
    }

    @Test
    public void escapeTags_String_ReplacesControlCharsBelowU0020_WithReplacementChar() {
        // include characters: 0x01, 0x02, 0x07 (bell)
        String input = "A" + "\u0001" + "B" + "\u0002" + "C" + "\u0007" + "D";
        String expected = "A\uFFFD" + "B\uFFFD" + "C\uFFFD" + "D";
        assertEquals(expected, Transform.escapeTags(input));
    }

    @Test
    public void escapeTags_String_AllowsTabNewlineCarriageReturn_Unchanged() {
        String input = "Line1\tLine2\nLine3\rEnd";
        // No unsafe chars (except allowed whitespace), should be unchanged and same instance
        String result = Transform.escapeTags(input);
        assertSame(input, result);
    }

    /* ----------------------------------------------------------------------
     * Tests for escapeTags(StringBuffer)
     * ---------------------------------------------------------------------- */

    @Test
    public void escapeTags_StringBuffer_EscapesAllRelevantCharacters() {
        StringBuffer buf = new StringBuffer("<a href='test'>& \"</a>");
        String result = Transform.escapeTags(buf);
        String expected = "&lt;a href=&#39;test&#39;&gt;&amp; &quot;&lt;/a&gt;";
        assertEquals(expected, result);
        // The buffer itself should have been mutated to the same escaped content
        assertEquals(expected, buf.toString());
    }

    @Test
    public void escapeTags_StringBuffer_ControlCharsReplacedWithReplacementChar() {
        StringBuffer buf = new StringBuffer("\u0000\u0005Start\u0008End");
        String result = Transform.escapeTags(buf);
        String expected = "\uFFFD\uFFFDStart\uFFFDEnd";
        assertEquals(expected, result);
        assertEquals(expected, buf.toString());
    }

    @Test
    public void escapeTags_StringBuffer_AllowedWhitespaceIsPreserved() {
        StringBuffer buf = new StringBuffer("First line\r\nSecond line\tThird");
        String result = Transform.escapeTags(buf);
        // No changes expected, same instance not guaranteed because method returns toString()
        assertEquals(buf.toString(), result);
    }

    @Test
    public void escapeTags_StringBuffer_MixedContent() {
        StringBuffer buf = new StringBuffer("Mix<&>'\"\u0003");
        String result = Transform.escapeTags(buf);
        String expected = "Mix&amp;lt;&amp;gt;&#39;&quot;\uFFFD";
        // Explanation:
        // '<' -> &lt;
        // '&' -> &amp;
        // '>' -> &gt;
        // '\'' -> &#39;
        // '"' -> &quot;
        // \u0003 -> replacement char
        assertEquals(expected, result);
    }

    /* ----------------------------------------------------------------------
     * Tests for appendEscapingCDATA(StringBuilder, String)
     * ---------------------------------------------------------------------- */

    @Test
    public void appendEscapingCDATA_NullString_DoesNotModifyOutput() {
        StringBuilder out = new StringBuilder("prefix");
        Transform.appendEscapingCDATA(out, null);
        assertEquals("prefix", out.toString());
    }

    @Test
    public void appendEscapingCDATA_NoCdataEnd_AppendsStringUnchanged() {
        StringBuilder out = new StringBuilder();
        String input = "regular text without cdata end";
        Transform.appendEscapingCDATA(out, input);
        assertEquals(input, out.toString());
    }

    @Test
    public void appendEscapingCDATA_SingleCdataEnd_EmbeddedCorrectly() {
        StringBuilder out = new StringBuilder();
        String input = "before]]>after";
        Transform.appendEscapingCDATA(out, input);
        String expected = "before" + Transform.CDATA_EMBEDED_END + "after";
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_MultipleCdataEnds_AllEmbedded() {
        StringBuilder out = new StringBuilder();
        String input = "a]]>b]]>c";
        Transform.appendEscapingCDATA(out, input);
        String expected = "a" + Transform.CDATA_EMBEDED_END + "b" + Transform.CDATA_EMBEDED_END + "c";
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_CdataEndAtStartAndEnd() {
        StringBuilder out = new StringBuilder();
        String input = "]]>middle]]>";
        Transform.appendEscapingCDATA(out, input);
        String expected = Transform.CDATA_EMBEDED_END + "middle" + Transform.CDATA_EMBEDED_END;
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_ConsecutiveCdataEnds_HandledSeparately() {
        StringBuilder out = new StringBuilder();
        String input = "x]]>]]>y";
        Transform.appendEscapingCDATA(out, input);
        // First ]]>, then second ]]>
        String expected = "x" + Transform.CDATA_EMBEDED_END + "" + Transform.CDATA_EMBEDED_END + "y";
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_ComplexMixedString() {
        StringBuilder out = new StringBuilder("START:");
        String input = "alpha]]>beta]]>gamma]]>delta";
        Transform.appendEscapingCDATA(out, input);
        String expected = "START:" +
                "alpha" + Transform.CDATA_EMBEDED_END +
                "beta" + Transform.CDATA_EMBEDED_END +
                "gamma" + Transform.CDATA_EMBEDED_END +
                "delta";
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_EmptyString_AppendsNothing() {
        StringBuilder out = new StringBuilder("init");
        Transform.appendEscapingCDATA(out, "");
        assertEquals("init", out.toString());
    }
}
