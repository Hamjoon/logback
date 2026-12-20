package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TransformTest {

    /* -------------------------------------------------------------
     *  Tests for public static String escapeTags(String input)
     * ------------------------------------------------------------- */

    @Test
    public void testEscapeTags_String_Null() {
        assertNull(Transform.escapeTags((String) null));
    }

    @Test
    public void testEscapeTags_String_Empty() {
        assertEquals("", Transform.escapeTags(""));
    }

    @Test
    public void testEscapeTags_String_NoUnsafeChars() {
        String safe = "Hello World 123";
        assertSame(safe, Transform.escapeTags(safe));
    }

    @Test
    public void testEscapeTags_String_AllSpecialChars() {
        String input = "<&>\"'";
        String expected = "&lt;&amp;&gt;&quot;&#39;";
        assertEquals(expected, Transform.escapeTags(input));
    }

    @Test
    public void testEscapeTags_String_ControlCharsReplaced() {
        // Characters below 0x20 (except \t \n \r) should become \uFFFD
        StringBuilder sb = new StringBuilder();
        sb.append('\u0001'); // will be replaced
        sb.append('\u0002'); // will be replaced
        sb.append('\t');     // allowed, stays as is
        sb.append('\n');     // allowed, stays as is
        sb.append('\r');     // allowed, stays as is
        String input = sb.toString();
        String result = Transform.escapeTags(input);
        // Expect two replacement characters followed by the three allowed control chars
        String expected = "\uFFFD\uFFFD\t\n\r";
        assertEquals(expected, result);
    }

    @Test
    public void testEscapeTags_String_MixedContent() {
        String input = "A<b>&\"'C\u0003D";
        // Expected: A&lt;b&gt;&amp;&quot;&#39;C\uFFFDD
        String expected = "A&lt;b&gt;&amp;&quot;&#39;C\uFFFDD";
        assertEquals(expected, Transform.escapeTags(input));
    }

    /* -------------------------------------------------------------
     *  Tests for public static String escapeTags(StringBuffer buf)
     * ------------------------------------------------------------- */

    @Test
    public void testEscapeTags_Buffer_Basic() {
        StringBuffer buf = new StringBuffer("<tag>&\"'</tag>");
        String expected = "&lt;tag&gt;&amp;&quot;&#39;&lt;/tag&gt;";
        assertEquals(expected, Transform.escapeTags(buf));
    }

    @Test
    public void testEscapeTags_Buffer_ControlChars() {
        StringBuffer buf = new StringBuffer();
        buf.append('\u0005'); // should become \uFFFD
        buf.append('\t');     // stays
        buf.append('a');      // stays
        String result = Transform.escapeTags(buf);
        assertEquals("\uFFFD\ta", result);
    }

    @Test
    public void testEscapeTags_Buffer_NoChanges() {
        StringBuffer buf = new StringBuffer("plain text");
        // No unsafe characters, method should return the same string value
        assertEquals("plain text", Transform.escapeTags(buf));
    }

    @Test
    public void testEscapeTags_Buffer_MultipleReplacements() {
        StringBuffer buf = new StringBuffer("<<>>&&\"''");
        // After each replacement the buffer grows, but the algorithm walks forward correctly
        String expected = "&lt;&lt;&gt;&gt;&amp;&amp;&quot;&#39;&#39;";
        assertEquals(expected, Transform.escapeTags(buf));
    }

    /* -------------------------------------------------------------
     *  Tests for public static void appendEscapingCDATA(StringBuilder output, String str)
     * ------------------------------------------------------------- */

    @Test
    public void testAppendEscapingCDATA_NullString() {
        StringBuilder out = new StringBuilder("prefix");
        Transform.appendEscapingCDATA(out, null);
        assertEquals("prefix", out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_NoCdataEnd() {
        StringBuilder out = new StringBuilder();
        Transform.appendEscapingCDATA(out, "simple text");
        assertEquals("simple text", out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_SingleCdataEnd() {
        StringBuilder out = new StringBuilder();
        String input = "start " + "<![CDATA[" + "inside" + "]]>" + " end";
        // The method only cares about the literal "]]>", not the surrounding CDATA markers.
        // It will replace the occurrence with CDATA_EMBEDED_END.
        String expected = "start " + "<![CDATA[" + "inside" + Transform.CDATA_EMBEDED_END + " end";
        Transform.appendEscapingCDATA(out, input);
        assertEquals(expected, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_MultipleCdataEnds() {
        StringBuilder out = new StringBuilder();
        String input = "a]]>b]]>c";
        // Each "]]>" becomes CDATA_EMBEDED_END
        String expected = "a" + Transform.CDATA_EMBEDED_END + "b" + Transform.CDATA_EMBEDED_END + "c";
        Transform.appendEscapingCDATA(out, input);
        assertEquals(expected, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_CdataEndAtStringStart() {
        StringBuilder out = new StringBuilder();
        String input = "]]>leading";
        String expected = Transform.CDATA_EMBEDED_END + "leading";
        Transform.appendEscapingCDATA(out, input);
        assertEquals(expected, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_CdataEndAtStringEnd() {
        StringBuilder out = new StringBuilder();
        String input = "trailing]]>";
        String expected = "trailing" + Transform.CDATA_EMBEDED_END;
        Transform.appendEscapingCDATA(out, input);
        assertEquals(expected, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_ConsecutiveCdataEnds() {
        StringBuilder out = new StringBuilder();
        String input = "x]]>]]>y";
        // Two consecutive endings should each be replaced
        String expected = "x" + Transform.CDATA_EMBEDED_END + Transform.CDATA_EMBEDED_END + "y";
        Transform.appendEscapingCDATA(out, input);
        assertEquals(expected, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_OutputAlreadyHasContent() {
        StringBuilder out = new StringBuilder("pre-");
        String input = "mid]]>post";
        String expected = "pre-mid" + Transform.CDATA_EMBEDED_END + "post";
        Transform.appendEscapingCDATA(out, input);
        assertEquals(expected, out.toString());
    }

    /* -------------------------------------------------------------
     *  Additional Edge‑Case Verification
     * ------------------------------------------------------------- */

    @Test
    public void testEscapeTags_String_BufferConsistency() {
        // Ensure that escapeTags(String) and escapeTags(StringBuffer) give identical results
        String original = "Mix<&>'\" \u0003 chars";
        String fromString = Transform.escapeTags(original);
        StringBuffer buf = new StringBuffer(original);
        String fromBuffer = Transform.escapeTags(buf);
        assertEquals(fromString, fromBuffer);
    }

    @Test
    public void testAppendEscapingCDATA_EmptyString() {
        StringBuilder out = new StringBuilder();
        Transform.appendEscapingCDATA(out, "");
        assertEquals("", out.toString());
    }
}
