package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FormattingConverterTest {

    /**
     * Simple concrete implementation of the abstract FormattingConverter.
     * It just returns the event (which we will use as a String) from {@code convert}.
     */
    private static class StringFormattingConverter extends FormattingConverter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    // -------------------------------------------------------------------------
    // 1. Public methods of FormattingConverter (extracted from the source)
    // -------------------------------------------------------------------------
    // final public FormatInfo getFormattingInfo()
    // final public void setFormattingInfo(FormatInfo formattingInfo)
    // final public void write(StringBuilder buf, E event)   // overrides Converter.write
    // -------------------------------------------------------------------------

    // -------------------------------------------------------------------------
    // 2. Basic functionality tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetAndSetFormattingInfo() {
        StringFormattingConverter conv = new StringFormattingConverter();
        assertNull("Initially formattingInfo should be null", conv.getFormattingInfo());

        FormatInfo fi = new FormatInfo(5, 10);
        conv.setFormattingInfo(fi);
        assertSame("FormattingInfo should be the same instance that was set", fi, conv.getFormattingInfo());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetFormattingInfoTwiceThrows() {
        StringFormattingConverter conv = new StringFormattingConverter();
        conv.setFormattingInfo(new FormatInfo(1, 2));
        // second call must fail
        conv.setFormattingInfo(new FormatInfo(3, 4));
    }

    @Test
    public void testWriteWithoutFormattingInfoJustAppends() {
        StringFormattingConverter conv = new StringFormattingConverter();
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "hello");
        assertEquals("hello", sb.toString());
    }

    // -------------------------------------------------------------------------
    // 3. Edge‑case / exception tests for write()
    // -------------------------------------------------------------------------

    @Test
    public void testWriteWhenConvertReturnsNullAndMinPositivePadsSpaces() {
        // Converter that returns null
        FormattingConverter<String> conv = new FormattingConverter<String>() {
            @Override
            public String convert(String event) {
                return null;
            }
        };
        FormatInfo fi = new FormatInfo(4, Integer.MAX_VALUE); // min = 4, max large
        conv.setFormattingInfo(fi);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "any");   // event is irrelevant, convert returns null
        assertEquals(4, sb.length());
        assertThat(sb.toString(), matchesPattern("^\\s{4}$"));
    }

    @Test
    public void testWriteWhenStringLongerThanMaxAndLeftTruncateTrue() {
        StringFormattingConverter conv = new StringFormattingConverter();
        FormatInfo fi = new FormatInfo(0, 5, false, true); // max=5, leftTruncate=true
        conv.setFormattingInfo(fi);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ABCDEFGHIJ"); // length 10 > max 5
        // left‑truncate keeps last 5 characters
        assertEquals("FGHIJ", sb.toString());
    }

    @Test
    public void testWriteWhenStringLongerThanMaxAndLeftTruncateFalse() {
        StringFormattingConverter conv = new StringFormattingConverter();
        FormatInfo fi = new FormatInfo(0, 5, false, false); // max=5, leftTruncate=false
        conv.setFormattingInfo(fi);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ABCDEFGHIJ"); // length 10 > max 5
        // right‑truncate keeps first 5 characters
        assertEquals("ABCDE", sb.toString());
    }

    @Test
    public void testWriteWhenStringShorterThanMinAndLeftPadTrue() {
        StringFormattingConverter conv = new StringFormattingConverter();
        FormatInfo fi = new FormatInfo(8, Integer.MAX_VALUE, true, false); // min=8, leftPad=true
        conv.setFormattingInfo(fi);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "cat"); // length 3 < min 8
        // left pad => spaces on the left
        String result = sb.toString();
        assertEquals(8, result.length());
        assertTrue("Result should end with original string", result.endsWith("cat"));
        assertThat(result, matchesPattern("^\\s{5}cat$"));
    }

    @Test
    public void testWriteWhenStringShorterThanMinAndLeftPadFalse() {
        StringFormattingConverter conv = new StringFormattingConverter();
        FormatInfo fi = new FormatInfo(8, Integer.MAX_VALUE, false, false); // min=8, leftPad=false
        conv.setFormattingInfo(fi);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "dog"); // length 3 < min 8
        // right pad => spaces on the right
        String result = sb.toString();
        assertEquals(8, result.length());
        assertTrue("Result should start with original string", result.startsWith("dog"));
        assertThat(result, matchesPattern("^dog\\s{5}$"));
    }

    @Test
    public void testWriteWhenStringLengthWithinMinAndMax() {
        StringFormattingConverter conv = new StringFormattingConverter();
        FormatInfo fi = new FormatInfo(2, 10); // min=2, max=10
        conv.setFormattingInfo(fi);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "hello"); // length 5 fits in [2,10]
        assertEquals("hello", sb.toString());
    }

    @Test
    public void testWriteWhenMinIsZeroAndStringIsNull() {
        // Converter that returns null
        FormattingConverter<String> conv = new FormattingConverter<String>() {
            @Override
            public String convert(String event) {
                return null;
            }
        };
        FormatInfo fi = new FormatInfo(0, 5); // min = 0
        conv.setFormattingInfo(fi);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "any");
        // No padding should be performed, buffer stays empty
        assertEquals(0, sb.length());
    }

    // -------------------------------------------------------------------------
    // 4. Additional sanity checks for internal state handling
    // -------------------------------------------------------------------------

    @Test
    public void testSetFormattingInfoAcceptsZeroMinAndMax() {
        StringFormattingConverter conv = new StringFormattingConverter();
        FormatInfo fi = new FormatInfo(0, 0);
        conv.setFormattingInfo(fi);
        assertSame(fi, conv.getFormattingInfo());
    }

    @Test
    public void testWriteWithZeroMaxTruncatesToEmptyString() {
        StringFormattingConverter conv = new StringFormattingConverter();
        FormatInfo fi = new FormatInfo(0, 0, false, false); // max = 0
        conv.setFormattingInfo(fi);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "anything");
        // max = 0 forces truncation to empty string
        assertEquals("", sb.toString());
    }

    @Test
    public void testWriteWhenFormattingInfoIsNullAndConvertReturnsNull() {
        // No FormattingInfo, convert returns null => should append "null" (as per StringBuilder.append)
        FormattingConverter<String> conv = new FormattingConverter<String>() {
            @Override
            public String convert(String event) {
                return null;
            }
        };
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignore");
        assertEquals("null", sb.toString());
    }
}
