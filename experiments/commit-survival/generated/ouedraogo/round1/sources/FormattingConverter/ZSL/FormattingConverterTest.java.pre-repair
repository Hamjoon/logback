package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class FormattingConverterTest {

    /**
     * Simple concrete implementation of the abstract FormattingConverter.
     * It just returns the event string unchanged.
     */
    private static class EchoConverter extends FormattingConverter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Helper that runs {@link FormattingConverter#write(StringBuilder, Object)}
     * and returns the resulting string.
     */
    private static String writeAndGetResult(FormattingConverter<String> conv,
                                            FormatInfo fmtInfo,
                                            String event) {
        if (fmtInfo != null) {
            conv.setFormattingInfo(fmtInfo);
        }
        StringBuilder sb = new StringBuilder();
        conv.write(sb, event);
        return sb.toString();
    }

    @Test
    public void testSetFormattingInfoOnceAndIllegalStateOnSecondSet() {
        FormattingConverter<String> conv = new EchoConverter();
        FormatInfo fmt = new FormatInfo(2, 5);
        conv.setFormattingInfo(fmt);
        assertSame(fmt, conv.getFormattingInfo());

        // second call must fail
        try {
            conv.setFormattingInfo(new FormatInfo(1, 3));
            fail("Expected IllegalStateException when setting FormattingInfo a second time");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("already set"));
        }
    }

    @Test
    public void testWriteWithoutFormattingInfoAppendsString() {
        FormattingConverter<String> conv = new EchoConverter();

        String result = writeAndGetResult(conv, null, "hello");
        assertEquals("hello", result);
    }

    @Test
    public void testWriteWithoutFormattingInfoAppendsNullLiteral() {
        FormattingConverter<String> conv = new EchoConverter();

        String result = writeAndGetResult(conv, null, null);
        // StringBuilder.append(null) produces the string "null"
        assertEquals("null", result);
    }

    @Test
    public void testWriteNullStringWithFormattingInfoPadsSpaces() {
        FormattingConverter<String> conv = new EchoConverter();

        // min > 0, max irrelevant when string is null
        FormatInfo fmt = new FormatInfo(4, 10);
        String result = writeAndGetResult(conv, fmt, null);
        // Expected 4 spaces
        assertEquals("    ", result);
    }

    @Test
    public void testWriteTruncateLeftWhenStringLongerThanMax() {
        FormattingConverter<String> conv = new EchoConverter();

        // leftTruncate = true, max = 3
        FormatInfo fmt = new FormatInfo(0, 3, false, true);
        String result = writeAndGetResult(conv, fmt, "ABCDEFGHI");
        // Should keep the rightmost 3 characters
        assertEquals("GHI", result);
    }

    @Test
    public void testWriteTruncateRightWhenStringLongerThanMax() {
        FormattingConverter<String> conv = new EchoConverter();

        // leftTruncate = false, max = 3
        FormatInfo fmt = new FormatInfo(0, 3, false, false);
        String result = writeAndGetResult(conv, fmt, "ABCDEFGHI");
        // Should keep the leftmost 3 characters
        assertEquals("ABC", result);
    }

    @Test
    public void testWriteLeftPadWhenStringShorterThanMin() {
        FormattingConverter<String> conv = new EchoConverter();

        // leftPad = true, min = 6
        FormatInfo fmt = new FormatInfo(6, 10, true, false);
        String result = writeAndGetResult(conv, fmt, "cat");
        // Expected 3 leading spaces followed by "cat"
        assertEquals("   cat", result);
        assertEquals(6, result.length());
    }

    @Test
    public void testWriteRightPadWhenStringShorterThanMin() {
        FormattingConverter<String> conv = new EchoConverter();

        // leftPad = false, min = 6
        FormatInfo fmt = new FormatInfo(6, 10, false, false);
        String result = writeAndGetResult(conv, fmt, "cat");
        // Expected "cat" followed by 3 spaces
        assertEquals("cat   ", result);
        assertEquals(6, result.length());
    }

    @Test
    public void testWriteWithinBoundsNoPaddingOrTruncation() {
        FormattingConverter<String> conv = new EchoConverter();

        // min = 2, max = 10, string length = 5 (within bounds)
        FormatInfo fmt = new FormatInfo(2, 10, false, false);
        String result = writeAndGetResult(conv, fmt, "hello");
        assertEquals("hello", result);
        // length unchanged
        assertEquals(5, result.length());
    }

    @Test
    public void testWriteExactMinNoPadding() {
        FormattingConverter<String> conv = new EchoConverter();

        // min = 4, max = 10, string length = 4
        FormatInfo fmt = new FormatInfo(4, 10, true, false);
        String result = writeAndGetResult(conv, fmt, "test");
        // Exactly min, no padding required
        assertEquals("test", result);
        assertEquals(4, result.length());
    }

    @Test
    public void testWriteExactMaxNoTruncation() {
        FormattingConverter<String> conv = new EchoConverter();

        // min = 0, max = 4, string length = 4
        FormatInfo fmt = new FormatInfo(0, 4, false, false);
        String result = writeAndGetResult(conv, fmt, "data");
        // Exactly max, no truncation
        assertEquals("data", result);
        assertEquals(4, result.length());
    }
}
