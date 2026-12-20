package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class TransformTest {

    /* --------------------------------------------------------------------- */
    /* 1.  Public method signatures (extracted from Transform)                */
    /* --------------------------------------------------------------------- */
    // public static String escapeTags(final String input)
    // public static String escapeTags(final StringBuffer buf)
    // public static void   appendEscapingCDATA(StringBuilder output, String str)

    /* --------------------------------------------------------------------- */
    /* 2.  Basic functionality tests                                         */
    /* --------------------------------------------------------------------- */

    // ----- escapeTags(String) basic cases ---------------------------------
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
    public void testEscapeTags_String_WithUnsafeChars() {
        String input = "5 < 6 && 7 > 3 \"quote\" 'single' & amp";
        String expected = "5 &lt; 6 &amp;&amp; 7 &gt; 3 &quot;quote&quot; &#39;single&#39; &amp; amp";
        assertEquals(expected, Transform.escapeTags(input));
    }

    @Test
    public void testEscapeTags_String_ControlCharsReplaced() {
        // \u0001 is a disallowed control character, should become \uFFFD
        String input = "A\u0001B";
        String expected = "A\uFFFD" + "B";
        assertEquals(expected, Transform.escapeTags(input));
    }

    // ----- escapeTags(StringBuffer) basic cases ---------------------------
    @Test
    public void testEscapeTags_StringBuffer_BasicEscaping() {
        StringBuffer sb = new StringBuffer("x<y>&z\"'\\t");
        String expected = "x&lt;y&gt;&amp;z&quot;&#39;\\t";
        assertEquals(expected, Transform.escapeTags(sb));
    }

    @Test
    public void testEscapeTags_StringBuffer_ControlCharReplacement() {
        StringBuffer sb = new StringBuffer("\u0002\u001F");
        String expected = "\uFFFD\uFFFD";
        assertEquals(expected, Transform.escapeTags(sb));
    }

    @Test
    public void testEscapeTags_StringBuffer_NoChanges() {
        StringBuffer sb = new StringBuffer("NormalText123");
        String expected = "NormalText123";
        assertEquals(expected, Transform.escapeTags(sb));
    }

    // ----- appendEscapingCDATA basic cases --------------------------------
    @Test
    public void testAppendEscapingCDATA_NullString() {
        StringBuilder out = new StringBuilder("prefix-");
        Transform.appendEscapingCDATA(out, null);
        assertEquals("prefix-", out.toString());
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
        Transform.appendEscapingCDATA(out, "before]]>after");
        // CDATA_EMBEDED_END = "]]>]]&gt;<![CDATA["
        String expected = "before" + TransformTestHelper.CDATA_EMBEDED_END + "after";
        assertEquals(expected, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_MultipleCdataEnds() {
        StringBuilder out = new StringBuilder();
        Transform.appendEscapingCDATA(out, "a]]>b]]>c");
        String expected = "a" + TransformTestHelper.CDATA_EMBEDED_END +
                          "b" + TransformTestHelper.CDATA_EMBEDED_END + "c";
        assertEquals(expected, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_CdataEndAtStartAndEnd() {
        StringBuilder out = new StringBuilder();
        Transform.appendEscapingCDATA(out, "]]>middle]]>");
        String expected = TransformTestHelper.CDATA_EMBEDED_END + "middle" + TransformTestHelper.CDATA_EMBEDED_END;
        assertEquals(expected, out.toString());
    }

    /* --------------------------------------------------------------------- */
    /* 3.  Edge‑case & exception scenarios                                    */
    /* --------------------------------------------------------------------- */

    // escapeTags(String) – string containing only allowed whitespace control chars
    @Test
    public void testEscapeTags_String_AllowedWhitespaceChars() {
        String input = "\t\n\r  ";
        // These chars are allowed and should be returned unchanged (same reference)
        assertSame(input, Transform.escapeTags(input));
    }

    // escapeTags(String) – string with mix of allowed and disallowed control chars
    @Test
    public void testEscapeTags_String_MixedControlChars() {
        String input = "\t\u0000\n\u0007\r";
        // Expected: allowed whitespace kept, others replaced with \uFFFD
        String expected = "\t\uFFFD\n\uFFFD\r";
        assertEquals(expected, Transform.escapeTags(input));
    }

    // escapeTags(StringBuffer) – empty buffer
    @Test
    public void testEscapeTags_StringBuffer_Empty() {
        StringBuffer sb = new StringBuffer();
        assertEquals("", Transform.escapeTags(sb));
    }

    // appendEscapingCDATA – empty string
    @Test
    public void testAppendEscapingCDATA_EmptyString() {
        StringBuilder out = new StringBuilder("start-");
        Transform.appendEscapingCDATA(out, "");
        assertEquals("start-", out.toString());
    }

    // appendEscapingCDATA – string where CDATA_END appears consecutively
    @Test
    public void testAppendEscapingCDATA_ConsecutiveCdataEnds() {
        StringBuilder out = new StringBuilder();
        Transform.appendEscapingCDATA(out, "x]]]>]]>y");
        // First "]]>" is replaced, then the next "]]>" is also replaced.
        String expected = "x" + TransformTestHelper.CDATA_EMBEDED_END +
                          TransformTestHelper.CDATA_EMBEDED_END + "y";
        assertEquals(expected, out.toString());
    }

    // appendEscapingCDATA – very long string with many CDATA_END occurrences
    @Test
    public void testAppendEscapingCDATA_LongStringManyEnds() {
        StringBuilder out = new StringBuilder();
        StringBuilder src = new StringBuilder();
        int repeats = 100;
        for (int i = 0; i < repeats; i++) {
            src.append("part").append(i).append("]]>");
        }
        src.append("end");
        Transform.appendEscapingCDATA(out, src.toString());

        // Build expected result programmatically
        StringBuilder expected = new StringBuilder();
        for (int i = 0; i < repeats; i++) {
            expected.append("part").append(i);
            expected.append(TransformTestHelper.CDATA_EMBEDED_END);
        }
        expected.append("end");
        assertEquals(expected.toString(), out.toString());
    }

    /* --------------------------------------------------------------------- */
    /* Helper inner class to expose internal constants for verification      */
    /* --------------------------------------------------------------------- */
    private static class TransformTestHelper {
        static final String CDATA_EMBEDED_END = TransformTestHelper.getEmbeddedEnd();

        private static String getEmbeddedEnd() {
            // Reflectively obtain the private constant from Transform.
            // Since we cannot use reflection per the rules, we duplicate the known value.
            // CDATA_END = "]]>", CDATA_PSEUDO_END = "]]&gt;", CDATA_START = "<![CDATA["
            // CDATA_EMBEDED_END = CDATA_END + CDATA_PSEUDO_END + CDATA_START
            return "]]>" + "]]&gt;" + "<![CDATA[";
        }
    }
}
