package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link FormattingConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API extraction and basic functionality</li>
 *   <li>Typical use‑cases (no formatting, padding, truncation)</li>
 *   <li>Edge‑cases such as {@code null} conversion result, zero/negative limits</li>
 *   <li>Exception handling (double‑setting of {@link FormatInfo})</li>
 * </ul>
 *
 * A minimal concrete subclass {@code TestFormattingConverter} is defined inside the test
 * file to provide a concrete implementation of the abstract {@code convert(E)} method.
 */
public class FormattingConverterTest {

    /** Simple concrete implementation that returns the supplied event string (or {@code null}). */
    private static class TestFormattingConverter extends FormattingConverter<String> {
        private final String toReturn;

        TestFormattingConverter(String toReturn) {
            this.toReturn = toReturn;
        }

        @Override
        public String convert(String event) {
            // The event argument is ignored – the converter always returns the preset value.
            return toReturn;
        }
    }

    /* ----------------------------------------------------------------------
     *  1. getFormattingInfo() / setFormattingInfo(FormatInfo)
     * ---------------------------------------------------------------------- */

    @Test
    public void testSetAndGetFormattingInfo() {
        FormattingConverter<String> conv = new TestFormattingConverter("hello");
        FormatInfo fi = new FormatInfo(5, 10);
        conv.setFormattingInfo(fi);
        assertSame("The returned FormatInfo must be the same instance that was set",
                fi, conv.getFormattingInfo());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetFormattingInfoTwiceThrows() {
        FormattingConverter<String> conv = new TestFormattingConverter("hello");
        conv.setFormattingInfo(new FormatInfo(1, 2));
        // Second call must fail
        conv.setFormattingInfo(new FormatInfo(3, 4));
    }

    /* ----------------------------------------------------------------------
     *  2. write(StringBuilder, E) – no FormattingInfo (plain pass‑through)
     * ---------------------------------------------------------------------- */

    @Test
    public void testWriteWithoutFormattingInfoAppendsRawString() {
        FormattingConverter<String> conv = new TestFormattingConverter("plain");
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignored-event");
        assertEquals("plain", sb.toString());
    }

    @Test
    public void testWriteWithoutFormattingInfoHandlesNull() {
        FormattingConverter<String> conv = new TestFormattingConverter(null);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignored-event");
        assertEquals("", sb.toString()); // null is treated as empty string
    }

    /* ----------------------------------------------------------------------
     *  3. write – padding (len < min)
     * ---------------------------------------------------------------------- */

    @Test
    public void testWriteRightPadWhenLeftPadIsFalse() {
        // min = 8, max = 10, leftPad = false => right‑pad with spaces
        FormatInfo fi = new FormatInfo(8, 10, false, false);
        FormattingConverter<String> conv = new TestFormattingConverter("abc");
        StringBuilder sb = new StringBuilder();
        conv.setFormattingInfo(fi);
        conv.write(sb, "ignored");
        assertEquals("abc     ", sb.toString()); // 5 spaces added on the right
    }

    @Test
    public void testWriteLeftPadWhenLeftPadIsTrue() {
        // leftPad = true => left‑pad with spaces
        FormatInfo fi = new FormatInfo(6, 10, true, false);
        FormattingConverter<String> conv = new TestFormattingConverter("xy");
        StringBuilder sb = new StringBuilder();
        conv.setFormattingInfo(fi);
        conv.write(sb, "ignored");
        assertEquals("    xy", sb.toString()); // 4 spaces on the left
    }

    @Test
    public void testWritePadWhenStringIsNullAndMinPositive() {
        // Null string should be treated as empty and padded to min width
        FormatInfo fi = new FormatInfo(4, 10, false, false);
        FormattingConverter<String> conv = new TestFormattingConverter(null);
        StringBuilder sb = new StringBuilder();
        conv.setFormattingInfo(fi);
        conv.write(sb, "ignored");
        assertEquals("    ", sb.toString()); // 4 spaces
    }

    /* ----------------------------------------------------------------------
     *  4. write – truncation (len > max)
     * ---------------------------------------------------------------------- */

    @Test
    public void testWriteRightTruncateWhenLeftTruncateIsFalse() {
        // max = 5, leftTruncate = false => keep first 5 chars
        FormatInfo fi = new FormatInfo(0, 5, false, false);
        FormattingConverter<String> conv = new TestFormattingConverter("ABCDEFGHIJ");
        StringBuilder sb = new StringBuilder();
        conv.setFormattingInfo(fi);
        conv.write(sb, "ignored");
        assertEquals("ABCDE", sb.toString());
    }

    @Test
    public void testWriteLeftTruncateWhenLeftTruncateIsTrue() {
        // leftTruncate = true => keep last 3 chars
        FormatInfo fi = new FormatInfo(0, 3, false, true);
        FormattingConverter<String> conv = new TestFormattingConverter("1234567");
        StringBuilder sb = new StringBuilder();
        conv.setFormattingInfo(fi);
        conv.write(sb, "ignored");
        assertEquals("567", sb.toString());
    }

    /* ----------------------------------------------------------------------
     *  5. write – length exactly between min and max (no padding/truncation)
     * ---------------------------------------------------------------------- */

    @Test
    public void testWriteWithinBoundsAppendsUnchanged() {
        FormatInfo fi = new FormatInfo(3, 10, false, false);
        FormattingConverter<String> conv = new TestFormattingConverter("abcd");
        StringBuilder sb = new StringBuilder();
        conv.setFormattingInfo(fi);
        conv.write(sb, "ignored");
        assertEquals("abcd", sb.toString()); // length 4 is between 3 and 10
    }

    /* ----------------------------------------------------------------------
     *  6. Edge cases for extreme values of min / max
     * ---------------------------------------------------------------------- */

    @Test
    public void testWriteWithMinZeroDoesNotPad() {
        FormatInfo fi = new FormatInfo(0, 10, true, false);
        FormattingConverter<String> conv = new TestFormattingConverter("hi");
        StringBuilder sb = new StringBuilder();
        conv.setFormattingInfo(fi);
        conv.write(sb, "ignored");
        // min = 0, so no padding even though leftPad = true
        assertEquals("hi", sb.toString());
    }

    @Test
    public void testWriteWithMaxZeroTruncatesToEmpty() {
        // max = 0 forces truncation to empty string regardless of content
        FormatInfo fi = new FormatInfo(0, 0, false, false);
        FormattingConverter<String> conv = new TestFormattingConverter("nonempty");
        StringBuilder sb = new StringBuilder();
        conv.setFormattingInfo(fi);
        conv.write(sb, "ignored");
        assertEquals("", sb.toString());
    }

    /* ----------------------------------------------------------------------
     *  7. Verify that write does not modify the original StringBuilder beyond expected
     * ---------------------------------------------------------------------- */

    @Test
    public void testWriteAppendsToExistingBufferContent() {
        FormattingConverter<String> conv = new TestFormattingConverter("X");
        StringBuilder sb = new StringBuilder("prefix-");
        conv.write(sb, "ignored");
        assertEquals("prefix-X", sb.toString());
    }
}
