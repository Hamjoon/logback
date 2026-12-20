package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class TransformTest {

    /* --------------------------------------------------------------------- */
    /*  Tests for public static String escapeTags(String)                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void escapeTags_nullInput_returnsNull() {
        assertNull(Transform.escapeTags((String) null));
    }

    @Test
    public void escapeTags_emptyString_returnsEmpty() {
        assertEquals("", Transform.escapeTags(""));
    }

    @Test
    public void escapeTags_stringWithoutUnsafeChars_isReturnedUnchanged() {
        String src = "Hello World 123";
        assertSame(src, Transform.escapeTags(src));
    }

    @Test
    public void escapeTags_stringWithSpecialXmlChars_isEscapedCorrectly() {
        String src = "a<b&c>\"d'e\f";
        // \f (form feed) is < 0x20 and not \t,\n,\r -> should become \uFFFD
        String expected = "a&lt;b&amp;c&gt;&quot;d&#39;e\uFFFD";
        assertEquals(expected, Transform.escapeTags(src));
    }

    @Test
    public void escapeTags_stringWithControlChars_isReplacedByObjectReplacementChar() {
        // 0x01 and 0x02 are illegal control chars
        String src = "\u0001Hello\u0002World";
        String expected = "\uFFFDHello\uFFFDWorld";
        assertEquals(expected, Transform.escapeTags(src));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for public static String escapeTags(StringBuffer)               */
    /* --------------------------------------------------------------------- */

    @Test
    public void escapeTags_StringBuffer_nullInput_behavesLikeStringVersion() {
        // The method expects a non‑null StringBuffer; passing null will throw NPE.
        try {
            Transform.escapeTags((StringBuffer) null);
            fail("Expected NullPointerException");
        } catch (NullPointerException e) {
            // expected
        }
    }

    @Test
    public void escapeTags_StringBuffer_escapesAllRelevantCharacters() {
        StringBuffer buf = new StringBuffer("a<b&c>\"d'e\f");
        // Expected same transformation as the String overload
        String expected = "a&lt;b&amp;c&gt;&quot;d&#39;e\uFFFD";
        assertEquals(expected, Transform.escapeTags(buf));
    }

    @Test
    public void escapeTags_StringBuffer_multipleReplacements_andIndexShift() {
        // This string contains characters that will be replaced with longer strings.
        // Ensure the algorithm correctly walks the buffer after each replacement.
        StringBuffer buf = new StringBuffer("<&><&>");
        String expected = "&lt;&amp;&gt;&lt;&amp;&gt;";
        assertEquals(expected, Transform.escapeTags(buf));
    }

    @Test
    public void escapeTags_StringBuffer_allowedWhitespace_isPreserved() {
        StringBuffer buf = new StringBuffer("\tLine1\nLine2\r");
        // No escaping should happen for tab, LF, CR.
        assertEquals("\tLine1\nLine2\r", Transform.escapeTags(buf));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for public static void appendEscapingCDATA(StringBuilder, String) */
    /* --------------------------------------------------------------------- */

    @Test
    public void appendEscapingCDATA_nullString_doesNothing() {
        StringBuilder out = new StringBuilder("prefix");
        Transform.appendEscapingCDATA(out, null);
        assertEquals("prefix", out.toString());
    }

    @Test
    public void appendEscapingCDATA_noCdataEnd_isAppendedVerbatim() {
        StringBuilder out = new StringBuilder();
        Transform.appendEscapingCDATA(out, "simple text");
        assertEquals("simple text", out.toString());
    }

    @Test
    public void appendEscapingCDATA_singleCdataEnd_isEscapedProperly() {
        StringBuilder out = new StringBuilder();
        String input = "before]]>after";
        // Expected: "before" + CDATA_EMBEDED_END + "after"
        String expected = "before" + "]]>]]&gt;<![CDATA[" + "after";
        Transform.appendEscapingCDATA(out, input);
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_multipleCdataEnds_areAllEscaped() {
        StringBuilder out = new StringBuilder();
        String input = "a]]>b]]>c";
        String expected = "a" + "]]>]]&gt;<![CDATA[" + "b" + "]]>]]&gt;<![CDATA[" + "c";
        Transform.appendEscapingCDATA(out, input);
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_cdataEndAtStringEnd_isHandled() {
        StringBuilder out = new StringBuilder();
        String input = "ends with cdata]]>";
        String expected = "ends with cdata" + "]]>]]&gt;<![CDATA[";
        Transform.appendEscapingCDATA(out, input);
        assertEquals(expected, out.toString());
    }

    @Test
    public void appendEscapingCDATA_cdataEndAtStringStart_isHandled() {
        StringBuilder out = new StringBuilder();
        String input = "]]>starts with cdata";
        String expected = "" + "]]>]]&gt;<![CDATA[" + "starts with cdata";
        Transform.appendEscapingCDATA(out, input);
        assertEquals(expected, out.toString());
    }

    @Test(expected = NullPointerException.class)
    public void appendEscapingCDATA_nullOutput_throwsNPE() {
        // The method does not guard against a null StringBuilder.
        Transform.appendEscapingCDATA(null, "anything");
    }

    @Test
    public void appendEscapingCDATA_emptyString_appendsNothing() {
        StringBuilder out = new StringBuilder("start");
        Transform.appendEscapingCDATA(out, "");
        assertEquals("start", out.toString());
    }
}
