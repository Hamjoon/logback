package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;

/**
 * Comprehensive unit tests for {@link FormattingConverter}.
 * The tests cover:
 * <ul>
 *   <li>Setting and retrieving {@link FormatInfo}</li>
 *   <li>Exception when trying to set {@code FormatInfo} twice</li>
 *   <li>All branches of the {@code write(StringBuilder, E)} method</li>
 *   <li>Behaviour when the converted string is {@code null}</li>
 * </ul>
 */
public class FormattingConverterTest {

    /**
     * Simple concrete implementation of {@link FormattingConverter} that returns the
     * supplied event string (or a predefined value) from {@code convert}.
     */
    private static class StringConverter extends FormattingConverter<String> {
        private final String valueToReturn;

        StringConverter() {
            this.valueToReturn = null;
        }

        StringConverter(String valueToReturn) {
            this.valueToReturn = valueToReturn;
        }

        @Override
        public String convert(String event) {
            // If a specific return value was supplied use it, otherwise return the event itself.
            return valueToReturn != null ? valueToReturn : event;
        }
    }

    @Test
    public void testSetAndGetFormattingInfo() {
        FormattingConverter<String> conv = new StringConverter();
        FormatInfo fi = new FormatInfo(2, 10);
        conv.setFormattingInfo(fi);
        assertSame("FormattingInfo should be the same instance that was set", fi, conv.getFormattingInfo());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetFormattingInfoTwiceThrows() {
        FormattingConverter<String> conv = new StringConverter();
        conv.setFormattingInfo(new FormatInfo(1, 5));
        // second call must fail
        conv.setFormattingInfo(new FormatInfo(2, 6));
    }

    @Test
    public void testWriteWithoutFormattingInfo() {
        FormattingConverter<String> conv = new StringConverter();
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "hello");
        assertEquals("When no FormattingInfo is set, the raw string should be appended", "hello", sb.toString());
    }

    @Test
    public void testWriteNullStringWithoutFormattingInfo() {
        // Converter that always returns null
        FormattingConverter<String> conv = new FormattingConverter<String>() {
            @Override
            public String convert(String event) {
                return null;
            }
        };
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "any");
        // StringBuilder.append(null) results in the literal "null"
        assertEquals("null", sb.toString());
    }

    @Test
    public void testWriteNullStringWithMinPadding() {
        FormattingConverter<String> conv = new FormattingConverter<String>() {
            @Override
            public String convert(String event) {
                return null;
            }
        };
        // request a minimum width of 5 characters
        FormatInfo fi = new FormatInfo(5, Integer.MAX_VALUE);
        conv.setFormattingInfo(fi);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignored");
        assertEquals("When converted value is null, it should be space‑padded to the minimum width",
                "     ", sb.toString());
    }

    @Test
    public void testWriteTruncateFromLeftWhenLeftTruncateIsTrue() {
        FormattingConverter<String> conv = new StringConverter("abcdefgh");
        // max = 5, leftTruncate = true -> keep the rightmost 5 chars
        FormatInfo fi = new FormatInfo(0, 5, false, true);
        conv.setFormattingInfo(fi);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignored");
        assertEquals("defgh", sb.toString());
    }

    @Test
    public void testWriteTruncateFromRightWhenLeftTruncateIsFalse() {
        FormattingConverter<String> conv = new StringConverter("abcdefgh");
        // max = 5, leftTruncate = false (default) -> keep the leftmost 5 chars
        FormatInfo fi = new FormatInfo(0, 5, false, false);
        conv.setFormattingInfo(fi);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignored");
        assertEquals("abcde", sb.toString());
    }

    @Test
    public void testWritePadLeftWhenLeftPadIsTrue() {
        FormattingConverter<String> conv = new StringConverter("ab");
        // min = 5, leftPad = true -> pad on the left with spaces
        FormatInfo fi = new FormatInfo(5, Integer.MAX_VALUE, true, false);
        conv.setFormattingInfo(fi);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignored");
        assertEquals("   ab", sb.toString());
    }

    @Test
    public void testWritePadRightWhenLeftPadIsFalse() {
        FormattingConverter<String> conv = new StringConverter("ab");
        // min = 5, leftPad = false -> pad on the right with spaces
        FormatInfo fi = new FormatInfo(5, Integer.MAX_VALUE, false, false);
        conv.setFormattingInfo(fi);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignored");
        assertEquals("ab   ", sb.toString());
    }

    @Test
    public void testWriteWhenLengthWithinBounds() {
        FormattingConverter<String> conv = new StringConverter("abcd");
        // min = 2, max = 10 -> length 4 is within bounds, no padding/truncation
        FormatInfo fi = new FormatInfo(2, 10, false, false);
        conv.setFormattingInfo(fi);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignored");
        assertEquals("abcd", sb.toString());
    }

    @Test
    public void testWriteWhenLengthEqualsMinAndMax() {
        FormattingConverter<String> conv = new StringConverter("12345");
        // min = max = 5
        FormatInfo fi = new FormatInfo(5, 5);
        conv.setFormattingInfo(fi);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignored");
        assertEquals("12345", sb.toString());
    }

    @Test
    public void testWriteWhenLengthLessThanMinAndLeftPadFalse() {
        FormattingConverter<String> conv = new StringConverter("x");
        // min = 4, leftPad = false -> right‑pad with spaces
        FormatInfo fi = new FormatInfo(4, Integer.MAX_VALUE, false, false);
        conv.setFormattingInfo(fi);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignored");
        assertEquals("x   ", sb.toString());
    }

    @Test
    public void testWriteWhenLengthGreaterThanMaxAndLeftTruncateFalse() {
        FormattingConverter<String> conv = new StringConverter("1234567");
        // max = 3, leftTruncate = false -> keep first 3 chars
        FormatInfo fi = new FormatInfo(0, 3, false, false);
        conv.setFormattingInfo(fi);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignored");
        assertEquals("123", sb.toString());
    }

    @Test
    public void testWriteWhenLengthGreaterThanMaxAndLeftTruncateTrue() {
        FormattingConverter<String> conv = new StringConverter("1234567");
        // max = 3, leftTruncate = true -> keep last 3 chars
        FormatInfo fi = new FormatInfo(0, 3, false, true);
        conv.setFormattingInfo(fi);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignored");
        assertEquals("567", sb.toString());
    }
}
