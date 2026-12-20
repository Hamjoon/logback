package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TransformTest {

    /* -------------------------------------------------------------
     *  Tests for public static String escapeTags(String input)
     * ------------------------------------------------------------- */

    @Test
    public void testEscapeTags_String_NullEmptyOrSafe() {
        // null and empty strings are returned unchanged
        assertNull(Transform.escapeTags((String) null));
        assertEquals("", Transform.escapeTags(""));

        // a string with no unsafe XML chars is returned unchanged (same reference)
        String safe = "Hello World";
        assertSame(safe, Transform.escapeTags(safe));

        // allowed control chars (tab, newline, carriage‑return) are also left untouched
        String allowed = "\t\n\r";
        assertSame(allowed, Transform.escapeTags(allowed));
    }

    @Test
    public void testEscapeTags_String_ReplacesAllSpecialAndControlChars() {
        // contains &, <, >, ", ', and two illegal control chars (\u0001, \u0002)
        String input = "A&B<C>D\"E'F\u0001\u0002";
        // Expected replacements:
        // & -> &amp;   < -> &lt;   > -> &gt;
        // " -> &quot;  ' -> &#39;  illegal control -> \uFFFD
        String expected = "A&amp;B&lt;C&gt;D&quot;E&#39;F\uFFFD\uFFFD";
        assertEquals(expected, Transform.escapeTags(input));
    }

    /* -------------------------------------------------------------
     *  Tests for public static String escapeTags(StringBuffer buf)
     * ------------------------------------------------------------- */

    @Test
    public void testEscapeTags_StringBuffer_AllReplacements() {
        StringBuffer buf = new StringBuffer("x&<>\'\"\u0003"); // \u0003 is illegal control char
        String result = Transform.escapeTags(buf);
        String expected = "x&amp;&lt;&gt;&#39;&quot;\uFFFD";

        assertEquals(expected, result);
        // The original buffer must have been mutated to the same escaped content
        assertEquals(expected, buf.toString());
    }

    @Test
    public void testEscapeTags_StringBuffer_NoChangeForAllowedControls() {
        StringBuffer buf = new StringBuffer("\t\n\r");
        String result = Transform.escapeTags(buf);
        assertEquals("\t\n\r", result);
        assertEquals("\t\n\r", buf.toString());
    }

    /* -------------------------------------------------------------
     *  Tests for public static void appendEscapingCDATA(StringBuilder, String)
     * ------------------------------------------------------------- */

    @Test
    public void testAppendEscapingCDATA_NullString() {
        StringBuilder out = new StringBuilder("prefix");
        Transform.appendEscapingCDATA(out, null);
        // No modification when str is null
        assertEquals("prefix", out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_NoCdataEnd() {
        StringBuilder out = new StringBuilder();
        Transform.appendEscapingCDATA(out, "plain text");
        assertEquals("plain text", out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_SingleCdataEnd() {
        StringBuilder out = new StringBuilder();
        Transform.appendEscapingCDATA(out, "abc]]>def");
        String expected = "abc" + Transform.CDATA_EMBEDED_END + "def";
        assertEquals(expected, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_MultipleCdataEnds() {
        StringBuilder out = new StringBuilder();
        Transform.appendEscapingCDATA(out, "1]]>2]]>3");
        String expected = "1" + Transform.CDATA_EMBEDED_END
                        + "2" + Transform.CDATA_EMBEDED_END
                        + "3";
        assertEquals(expected, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_CdataEndAtStringBoundaries() {
        // CDATA end at the very beginning
        StringBuilder out1 = new StringBuilder();
        Transform.appendEscapingCDATA(out1, "]]>start");
        assertEquals(Transform.CDATA_EMBEDED_END + "start", out1.toString());

        // CDATA end at the very end
        StringBuilder out2 = new StringBuilder();
        Transform.appendEscapingCDATA(out2, "end]]>");
        assertEquals("end" + Transform.CDATA_EMBEDED_END, out2.toString());
    }

    @Test
    public void testAppendEscapingCDATA_ComplexMixedContent() {
        StringBuilder out = new StringBuilder();
        String input = "a]]>b<c]]>d";
        // Only the CDATA_END marker is escaped; other characters stay as‑is
        String expected = "a" + Transform.CDATA_EMBEDED_END
                        + "b<c" + Transform.CDATA_EMBEDED_END
                        + "d";
        Transform.appendEscapingCDATA(out, input);
        assertEquals(expected, out.toString());
    }
}
