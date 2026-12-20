package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormattingConverter;
import ch.qos.logback.core.pattern.Converter;
import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit tests for {@link FormattingConverter}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>setting and retrieving {@link FormatInfo}</li>
 *   <li>the illegal‑state behaviour when trying to set {@code FormatInfo} twice</li>
 *   <li>the {@code write} method with all branches:
 *       <ul>
 *         <li>no {@code FormatInfo}</li>
 *         <li>null conversion result with padding</li>
 *         <li>truncation (left and right)</li>
 *         <li>padding (left and right)</li>
 *         <li>the “no‑op” path when the length is already within limits</li>
 *       </ul>
 *   </li>
 * </ul>
 */
public class FormattingConverterTest {

    /**
     * Simple concrete implementation of {@link FormattingConverter}
     * that returns the supplied event unchanged.
     */
    private static class EchoConverter extends FormattingConverter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    /**
     * Concrete implementation that always returns {@code null}
     * from {@link #convert(Object)} – useful for the null‑value tests.
     */
    private static class NullReturningConverter extends FormattingConverter<String> {
        @Override
        public String convert(String event) {
            return null;
        }
    }

    @Test
    public void testSetAndGetFormattingInfo() {
        EchoConverter conv = new EchoConverter();
        FormatInfo fi = new FormatInfo(2, 10);
        conv.setFormattingInfo(fi);
        assertSame("FormattingInfo retrieved must be the same instance that was set",
                fi, conv.getFormattingInfo());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetFormattingInfoTwiceThrows() {
        EchoConverter conv = new EchoConverter();
        conv.setFormattingInfo(new FormatInfo(1, 5));
        // second call must fail
        conv.setFormattingInfo(new FormatInfo(2, 6));
    }

    @Test
    public void testWriteWithoutFormattingInfo() {
        EchoConverter conv = new EchoConverter(); // formattingInfo stays null
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "hello");
        assertEquals("When no FormattingInfo is set, the raw string must be appended",
                "hello", sb.toString());
    }

    @Test
    public void testWriteNullStringWithMinPadding() {
        NullReturningConverter conv = new NullReturningConverter();
        // min = 5, max is irrelevant for a null value
        conv.setFormattingInfo(new FormatInfo(5, 100));
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "any");
        assertEquals("When conversion result is null, a buffer of spaces of length 'min' is expected",
                5, sb.length());
        assertThat(sb.toString(), Matchers.matchesPattern("^\\s{5}$"));
    }

    @Test
    public void testWriteStringLongerThanMaxRightTruncate() {
        EchoConverter conv = new EchoConverter();
        // max = 3, leftTruncate = false (default) -> keep first 3 chars
        conv.setFormattingInfo(new FormatInfo(0, 3));
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "abcdef");
        assertEquals("Right truncation (default) should keep the leftmost characters",
                "abc", sb.toString());
    }

    @Test
    public void testWriteStringLongerThanMaxLeftTruncate() {
        EchoConverter conv = new EchoConverter();
        // max = 3, leftTruncate = true -> keep last 3 chars
        conv.setFormattingInfo(new FormatInfo(0, 3, false, true));
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "abcdef");
        assertEquals("Left truncation should keep the rightmost characters",
                "def", sb.toString());
    }

    @Test
    public void testWriteStringShorterThanMinLeftPad() {
        EchoConverter conv = new EchoConverter();
        // min = 5, leftPad = true
        conv.setFormattingInfo(new FormatInfo(5, 10, true, false));
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ab");
        assertEquals("Result length must equal the configured minimum",
                5, sb.length());
        assertEquals("Left padding must add spaces before the original string",
                "   ab", sb.toString());
    }

    @Test
    public void testWriteStringShorterThanMinRightPad() {
        EchoConverter conv = new EchoConverter();
        // min = 5, leftPad = false (right padding)
        conv.setFormattingInfo(new FormatInfo(5, 10, false, false));
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ab");
        assertEquals("Result length must equal the configured minimum",
                5, sb.length());
        assertEquals("Right padding must add spaces after the original string",
                "ab   ", sb.toString());
    }

    @Test
    public void testWriteStringLengthWithinMinAndMax() {
        EchoConverter conv = new EchoConverter();
        // min = 2, max = 5, no padding/truncation flags needed
        conv.setFormattingInfo(new FormatInfo(2, 5));
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "abc"); // length 3 is between 2 and 5
        assertEquals("When length is within bounds, the string must be unchanged",
                "abc", sb.toString());
    }

    @Test
    public void testWriteStringExactlyMinNoPadding() {
        EchoConverter conv = new EchoConverter();
        // min = 4, max = 10, leftPad = true (but length already meets min)
        conv.setFormattingInfo(new FormatInfo(4, 10, true, false));
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "test"); // length == min
        assertEquals("When length equals min, no padding should be added",
                "test", sb.toString());
    }

    @Test
    public void testWriteStringExactlyMaxNoTruncate() {
        EchoConverter conv = new EchoConverter();
        // max = 4, leftTruncate = true (but length already meets max)
        conv.setFormattingInfo(new FormatInfo(0, 4, false, true));
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "test"); // length == max
        assertEquals("When length equals max, no truncation should occur",
                "test", sb.toString());
    }
}
