package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;

public class TransformTest {

    /* -------------------------------------------------------------
     *  Public method signatures extracted from Transform
     * -------------------------------------------------------------
     * public static String escapeTags(final String input)
     * public static String escapeTags(final StringBuffer buf)
     * public static void   appendEscapingCDATA(StringBuilder output, String str)
     * ------------------------------------------------------------- */

    /* ==================== BASIC TESTS ==================== */

    @Test
    public void escapeTags_nullInput_returnsNull() {
        assertNull(Transform.escapeTags((String) null));
    }

    @Test
    public void escapeTags_emptyString_returnsEmpty() {
        assertEquals("", Transform.escapeTags(""));
    }

    @Test
    public void escapeTags_stringWithoutUnsafeChars_returnsSameInstance() {
        String input = "Hello World 123";
        // method returns the original reference when no unsafe chars are found
        assertSame(input, Transform.escapeTags(input));
    }

    @Test
    public void escapeTags_stringWithVariousUnsafeChars_isEscapedCorrectly() {
        // contains <, >, &, ", ', and a control character \u0001
        String input = "a<b&c>\"d'e\u0001";
        String expected = "a&lt;b&amp;c&gt;&quot;d&#39;e\uFFFD";
        assertEquals(expected, Transform.escapeTags(input));
    }

    @Test
    public void escapeTags_stringBufferBasicEscaping() {
        StringBuffer sb = new StringBuffer("a<b&c>\"d'e\u0002");
        Transform.escapeTags(sb);
        String expected = "a&lt;b&amp;c&gt;&quot;d&#39;e\uFFFD";
        assertEquals(expected, sb.toString());
    }

    @Test
    public void escapeTags_stringBufferAllowedControlChars_arePreserved() {
        StringBuffer sb = new StringBuffer("\t\n\r");
        Transform.escapeTags(sb);
        assertEquals("\t\n\r", sb.toString());
    }

    @Test(expected = NullPointerException.class)
    public void escapeTags_stringBufferNull_throwsNPE() {
        Transform.escapeTags((StringBuffer) null);
    }

    @Test
    public void appendEscapingCDATA_nullStringDoesNothing() {
        StringBuilder out = new StringBuilder("prefix");
        Transform.appendEscapingCDATA(out, null);
        assertEquals("prefix", out.toString());
    }

    @Test
    public void appendEscapingCDATA_stringWithoutCdataEnd_isAppendedVerbatim() {
        StringBuilder out = new StringBuilder();
        Transform.appendEscapingCDATA(out, "Just a normal string");
        assertEquals("Just a normal string", out.toString());
    }

    @Test
    public void appendEscapingCDATA_stringWithSingleCdataEnd_isEscaped() {
        StringBuilder out = new StringBuilder();
        Transform.appendEscapingCDATA(out, "abc]]>def");
        String expected = "abc" + "]]>]]&gt;<![CDATA[" + "def";
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_stringWithMultipleCdataEnds_areAllEscaped() {
        StringBuilder out = new StringBuilder();
        Transform.appendEscapingCDATA(out, "start]]>middle]]>end");
        String embedded = "]]>]]&gt;<![CDATA[";
        String expected = "start" + embedded + "middle" + embedded + "end";
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_cdataEndAtStringStart_isHandled() {
        StringBuilder out = new StringBuilder();
        Transform.appendEscapingCDATA(out, "]]>startsHere");
        String expected = "" + "]]>]]&gt;<![CDATA[" + "startsHere";
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_cdataEndAtStringEnd_isHandled() {
        StringBuilder out = new StringBuilder();
        Transform.appendEscapingCDATA(out, "endsHere]]>");
        String expected = "endsHere" + "]]>]]&gt;<![CDATA["; // trailing embedded part, then empty suffix
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_consecutiveCdataEnds_areEachEscaped() {
        StringBuilder out = new StringBuilder();
        Transform.appendEscapingCDATA(out, "a]]>]]>b");
        String embedded = "]]>]]&gt;<![CDATA[";
        String expected = "a" + embedded + "" + embedded + "b";
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_complexMix_isEscapedCorrectly() {
        StringBuilder out = new StringBuilder();
        String input = "pre]]>mid1]]>mid2]]>post";
        String embedded = "]]>]]&gt;<![CDATA[";
        String expected = "pre" + embedded + "mid1" + embedded + "mid2" + embedded + "post";
        Transform.appendEscapingCDATA(out, input);
        assertEquals(expected, out.toString());
    }
}
