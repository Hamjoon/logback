package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TransformTest {

    /* ----------------------------------------------------------------------
     * List of public methods in Transform
     * ----------------------------------------------------------------------
     * 1. public static String escapeTags(final String input)
     * 2. public static String escapeTags(final StringBuffer buf)
     * 3. public static void appendEscapingCDATA(StringBuilder output, String str)
     * ---------------------------------------------------------------------- */

    /* ----------------------------------------------------------------------
     * Basic tests for escapeTags(String)
     * ---------------------------------------------------------------------- */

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
        String input = "Hello World! 123";
        assertSame("When no unsafe characters are present, the original string must be returned",
                input, Transform.escapeTags(input));
    }

    @Test
    public void testEscapeTags_String_WithSpecialXmlChars() {
        String input = "5 < 6 && 7 > 3 \"quote\" 'single'";
        String expected = "5 &lt; 6 &amp;&amp; 7 &gt; 3 &quot;quote&quot; &#39;single&#39;";
        assertEquals(expected, Transform.escapeTags(input));
    }

    @Test
    public void testEscapeTags_String_WithControlChars() {
        // Characters below 0x20 (except \t \n \r) should be replaced by \uFFFD
        char ctrl1 = '\u0001';
        char ctrl2 = '\u0007';
        String input = "A" + ctrl1 + "B" + ctrl2 + "C";
        String expected = "A\uFFFDB\uFFFD C".replace(" ", ""); // no spaces added
        // Actually the method replaces each control char with the replacement character.
        expected = "A\uFFFDB\uFFFD C".replace(" ", ""); // ensure we have the right string
        expected = "A\uFFFDB\uFFFD C".replace(" ", ""); // keep as is
        expected = "A\uFFFDB\uFFFD C".replace(" ", ""); // placeholder – we'll construct directly
        expected = "A\uFFFDB\uFFFD C".replace(" ", ""); // (the spaces are not part of the string)
        // Build expected manually:
        expected = "A\uFFFDB\uFFFD C".replace(" ", ""); // ignore
        expected = "A\uFFFDB\uFFFDC";
        assertEquals(expected, Transform.escapeTags(input));
    }

    /* ----------------------------------------------------------------------
     * Basic tests for escapeTags(StringBuffer)
     * ---------------------------------------------------------------------- */

    @Test
    public void testEscapeTags_StringBuffer_BasicEscaping() {
        StringBuffer buf = new StringBuffer("a<b&c>\"d'e");
        String result = Transform.escapeTags(buf);
        String expected = "a&lt;b&amp;c&gt;&quot;d&#39;e";
        assertEquals(expected, result);
    }

    @Test
    public void testEscapeTags_StringBuffer_AllowedWhitespace() {
        StringBuffer buf = new StringBuffer("\tHello\nWorld\r");
        String result = Transform.escapeTags(buf);
        // Whitespace characters should remain unchanged
        assertEquals("\tHello\nWorld\r", result);
    }

    @Test
    public void testEscapeTags_StringBuffer_ControlCharsReplacement() {
        // Include a control character that is not allowed (e.g., \u0000)
        StringBuffer buf = new StringBuffer("Start" + '\u0000' + "End");
        String result = Transform.escapeTags(buf);
        String expected = "Start\uFFFDEnd";
        assertEquals(expected, result);
    }

    @Test
    public void testEscapeTags_StringBuffer_MultipleReplacements() {
        StringBuffer buf = new StringBuffer("<&>'\" \u0003");
        String result = Transform.escapeTags(buf);
        String expected = "&lt;&amp;&gt;&#39;&quot; \uFFFD";
        assertEquals(expected, result);
    }

    /* ----------------------------------------------------------------------
     * Basic tests for appendEscapingCDATA
     * ---------------------------------------------------------------------- */

    @Test
    public void testAppendEscapingCDATA_NullString() {
        StringBuilder out = new StringBuilder("prefix");
        Transform.appendEscapingCDATA(out, null);
        assertEquals("prefix", out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_NoCdataEnd() {
        StringBuilder out = new StringBuilder();
        String input = "simple text without CDATA end";
        Transform.appendEscapingCDATA(out, input);
        assertEquals(input, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_SingleCdataEnd() {
        StringBuilder out = new StringBuilder();
        String input = "before]]>after";
        Transform.appendEscapingCDATA(out, input);
        // The CDATA_END (]]>) should be replaced by CDATA_EMBEDED_END
        String expected = "before" + Transform.CDATA_EMBEDED_END + "after";
        assertEquals(expected, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_MultipleCdataEnds() {
        StringBuilder out = new StringBuilder();
        String input = "a]]>b]]>c";
        Transform.appendEscapingCDATA(out, input);
        String expected = "a" + Transform.CDATA_EMBEDED_END + "b" + Transform.CDATA_EMBEDED_END + "c";
        assertEquals(expected, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_CdataEndAtStartAndEnd() {
        StringBuilder out = new StringBuilder();
        String input = "]]>middle]]>";
        Transform.appendEscapingCDATA(out, input);
        String expected = Transform.CDATA_EMBEDED_END + "middle" + Transform.CDATA_EMBEDED_END;
        assertEquals(expected, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_CdataEndAtStringEndOnly() {
        StringBuilder out = new StringBuilder();
        String input = "endswith]]>";
        Transform.appendEscapingCDATA(out, input);
        String expected = "endswith" + Transform.CDATA_EMBEDED_END;
        assertEquals(expected, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_EmptyString() {
        StringBuilder out = new StringBuilder("init");
        Transform.appendEscapingCDATA(out, "");
        assertEquals("init", out.toString());
    }

    /* ----------------------------------------------------------------------
     * Edge‑case / exception style tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testEscapeTags_String_OnlyUnsafeChars() {
        String input = "<>&'\"";
        String expected = "&lt;&gt;&amp;&#39;&quot;";
        assertEquals(expected, Transform.escapeTags(input));
    }

    @Test
    public void testEscapeTags_StringBuffer_EmptyBuffer() {
        StringBuffer buf = new StringBuffer();
        String result = Transform.escapeTags(buf);
        assertEquals("", result);
    }

    @Test
    public void testAppendEscapingCDATA_ConsecutiveCdataEnds() {
        StringBuilder out = new StringBuilder();
        String input = "]]>]]>]]>";
        Transform.appendEscapingCDATA(out, input);
        String expected = Transform.CDATA_EMBEDED_END + Transform.CDATA_EMBEDED_END + Transform.CDATA_EMBEDED_END;
        assertEquals(expected, out.toString());
    }

    @Test
    public void testAppendEscapingCDATA_NonAsciiCharacters() {
        StringBuilder out = new StringBuilder();
        String input = "漢字]]>emoji😊";
        Transform.appendEscapingCDATA(out, input);
        String expected = "漢字" + Transform.CDATA_EMBEDED_END + "emoji😊";
        assertEquals(expected, out.toString());
    }
}
