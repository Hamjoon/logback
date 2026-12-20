package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FormattingConverterTest {

    /**
     * Simple concrete implementation of the abstract {@link FormattingConverter}
     * that just returns the event string (or null) unchanged.
     */
    private static class EchoConverter extends FormattingConverter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Helper to create a new converter for each test.
     */
    private EchoConverter newConverter() {
        return new EchoConverter();
    }

    /* ---------------------------------------------------------------------- */
    /*  getFormattingInfo() / setFormattingInfo()                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testSetAndGetFormattingInfo() {
        EchoConverter conv = newConverter();
        FormatInfo info = new FormatInfo(5, 10);
        conv.setFormattingInfo(info);
        assertSame("FormattingInfo returned by getter must be the same instance set",
                info, conv.getFormattingInfo());

        // second call must fail
        try {
            conv.setFormattingInfo(new FormatInfo(1, 2));
            fail("Second call to setFormattingInfo must throw IllegalStateException");
        } catch (IllegalStateException e) {
            // expected
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  write() – no FormattingInfo (pass‑through)                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testWriteWithoutFormattingInfo() {
        EchoConverter conv = newConverter();
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "hello");
        assertEquals("When no FormattingInfo is set, the string must be appended unchanged",
                "hello", sb.toString());
    }

    /* ---------------------------------------------------------------------- */
    /*  write() – null conversion result, min > 0 (space padding)            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testWriteNullStringWithMinPadding() {
        EchoConverter conv = new EchoConverter() {
            @Override
            public String convert(String event) {
                return null; // force null result
            }
        };
        FormatInfo info = new FormatInfo(4, Integer.MAX_VALUE);
        conv.setFormattingInfo(info);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "anything");
        assertEquals("When conversion result is null, exactly 'min' spaces must be added",
                "    ", sb.toString());
    }

    /* ---------------------------------------------------------------------- */
    /*  write() – truncate on the right (default)                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testWriteTruncateRight() {
        EchoConverter conv = newConverter();
        // max smaller than the string length, leftTruncate = false (default)
        FormatInfo info = new FormatInfo(0, 3, false, false);
        conv.setFormattingInfo(info);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "abcdef");
        // expected first 3 characters
        assertEquals("abcdef".substring(0, 3), sb.toString());
    }

    /* ---------------------------------------------------------------------- */
    /*  write() – truncate on the left (leftTruncate = true)                  */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testWriteTruncateLeft() {
        EchoConverter conv = newConverter();
        // max = 4, leftTruncate = true
        FormatInfo info = new FormatInfo(0, 4, false, true);
        conv.setFormattingInfo(info);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "1234567");
        // expected last 4 characters
        assertEquals("1234567".substring(7 - 4), sb.toString());
    }

    /* ---------------------------------------------------------------------- */
    /*  write() – pad on the right (default)                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testWritePadRight() {
        EchoConverter conv = newConverter();
        // min = 6, string length = 3, leftPad = false (default)
        FormatInfo info = new FormatInfo(6, Integer.MAX_VALUE, false, false);
        conv.setFormattingInfo(info);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "abc");
        // expected "abc" followed by 3 spaces
        assertEquals("abc" + "   ", sb.toString());
    }

    /* ---------------------------------------------------------------------- */
    /*  write() – pad on the left (leftPad = true)                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testWritePadLeft() {
        EchoConverter conv = newConverter();
        // min = 5, leftPad = true
        FormatInfo info = new FormatInfo(5, Integer.MAX_VALUE, true, false);
        conv.setFormattingInfo(info);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "XY");
        // expected 3 spaces + "XY"
        assertEquals("   XY", sb.toString());
    }

    /* ---------------------------------------------------------------------- */
    /*  write() – string length already within [min,max]                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testWriteWithinBounds() {
        EchoConverter conv = newConverter();
        // min = 2, max = 10, string length = 4
        FormatInfo info = new FormatInfo(2, 10, false, false);
        conv.setFormattingInfo(info);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "test");
        assertEquals("test", sb.toString());
    }

    /* ---------------------------------------------------------------------- */
    /*  write() – zero‑length min (should not pad)                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testWriteZeroMinDoesNotPad() {
        EchoConverter conv = newConverter();
        // min = 0, max = 5, string length = 2
        FormatInfo info = new FormatInfo(0, 5, false, false);
        conv.setFormattingInfo(info);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "OK");
        assertEquals("OK", sb.toString());
    }

    /* ---------------------------------------------------------------------- */
    /*  write() – max equals string length (no truncation)                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testWriteMaxEqualsLength() {
        EchoConverter conv = newConverter();
        // max = 4, string length = 4
        FormatInfo info = new FormatInfo(0, 4, false, false);
        conv.setFormattingInfo(info);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "1234");
        assertEquals("1234", sb.toString());
    }

    /* ---------------------------------------------------------------------- */
    /*  write() – very large max (no effect)                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testWriteWithVeryLargeMax() {
        EchoConverter conv = newConverter();
        // max > typical length, no truncation
        FormatInfo info = new FormatInfo(0, 1024, false, false);
        conv.setFormattingInfo(info);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "short");
        assertEquals("short", sb.toString());
    }
}
