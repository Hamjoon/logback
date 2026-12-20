package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.IllegalStateException;

/**
 * Unit tests for {@link FormattingConverter}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API discovery</li>
 *   <li>Basic functional behaviour of {@code getFormattingInfo}, {@code setFormattingInfo}
 *       and {@code write}</li>
 *   <li>Edge‑cases such as null strings, padding, truncation and repeated
 *       {@code setFormattingInfo} calls.</li>
 * </ul>
 */
public class FormattingConverterTest {

    /**
     * Simple concrete implementation of the abstract {@link FormattingConverter}
     * that just returns the event string unchanged.
     */
    private static class EchoConverter extends FormattingConverter<String> {
        @Override
        public String convert(String event) {
            return event;
        }
    }

    // ------------------------------------------------------------------------
    // 1.  Public method signatures (extracted from the source)
    // ------------------------------------------------------------------------
    // final public FormatInfo getFormattingInfo()
    // final public void setFormattingInfo(FormatInfo formattingInfo)
    // final public void write(StringBuilder buf, E event)

    // ------------------------------------------------------------------------
    // 2.  Basic functional tests
    // ------------------------------------------------------------------------

    @Test
    public void testGetAndSetFormattingInfo() {
        EchoConverter conv = new EchoConverter();
        FormatInfo fi = new FormatInfo(5, 10);
        conv.setFormattingInfo(fi);
        assertSame("FormattingInfo should be the same instance that was set", fi, conv.getFormattingInfo());
    }

    @Test(expected = IllegalStateException.class)
    public void testSetFormattingInfoTwiceThrows() {
        EchoConverter conv = new EchoConverter();
        conv.setFormattingInfo(new FormatInfo(1, 2));
        // second call must fail
        conv.setFormattingInfo(new FormatInfo(3, 4));
    }

    @Test
    public void testWriteWithoutFormattingInfo_AppendsString() {
        EchoConverter conv = new EchoConverter(); // formattingInfo == null
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "hello");
        assertEquals("hello", sb.toString());
    }

    @Test
    public void testWriteWithoutFormattingInfo_NullStringAppended() {
        // convert returns null, formattingInfo is null → null is appended (StringBuilder adds "null")
        EchoConverter conv = new EchoConverter() {
            @Override
            public String convert(String event) {
                return null;
            }
        };
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "any");
        assertEquals("null", sb.toString());
    }

    // ------------------------------------------------------------------------
    // 3.  Edge‑case tests (null string, padding, truncation, etc.)
    // ------------------------------------------------------------------------

    @Test
    public void testWriteWithNullStringAndMinPadding() {
        EchoConverter conv = new EchoConverter() {
            @Override
            public String convert(String event) {
                return null;
            }
        };
        FormatInfo fi = new FormatInfo(4, 10); // min = 4, max = 10
        conv.setFormattingInfo(fi);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ignored");
        // Expect 4 spaces (SpacePadder.spacePad pads with spaces)
        assertEquals("    ", sb.toString());
    }

    @Test
    public void testWriteTruncateRightWhenLeftTruncateFalse() {
        EchoConverter conv = new EchoConverter();
        FormatInfo fi = new FormatInfo(0, 3, false, false); // max = 3, leftTruncate = false
        conv.setFormattingInfo(fi);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "abcdef");
        // keep leftmost 3 characters
        assertEquals("abc", sb.toString());
    }

    @Test
    public void testWriteTruncateLeftWhenLeftTruncateTrue() {
        EchoConverter conv = new EchoConverter();
        FormatInfo fi = new FormatInfo(0, 3, false, true); // max = 3, leftTruncate = true
        conv.setFormattingInfo(fi);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "abcdef");
        // keep rightmost 3 characters
        assertEquals("def", sb.toString());
    }

    @Test
    public void testWritePadRightWhenLeftPadFalse() {
        EchoConverter conv = new EchoConverter();
        FormatInfo fi = new FormatInfo(6, 10, false, false); // min = 6, leftPad = false
        conv.setFormattingInfo(fi);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "abc");
        // right‑pad with spaces to length 6 → "abc   "
        assertEquals("abc   ", sb.toString());
    }

    @Test
    public void testWritePadLeftWhenLeftPadTrue() {
        EchoConverter conv = new EchoConverter();
        FormatInfo fi = new FormatInfo(6, 10, true, false); // min = 6, leftPad = true
        conv.setFormattingInfo(fi);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "xyz");
        // left‑pad with spaces to length 6 → "   xyz"
        assertEquals("   xyz", sb.toString());
    }

    @Test
    public void testWriteExactLengthNoPaddingOrTruncation() {
        EchoConverter conv = new EchoConverter();
        FormatInfo fi = new FormatInfo(5, 5, false, false); // min = max = 5
        conv.setFormattingInfo(fi);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "12345");
        assertEquals("12345", sb.toString());
    }

    @Test
    public void testWriteStringLongerThanMaxButMinLargerThanMax() {
        // This scenario is artificial but verifies the branching order:
        // length > max → truncation happens irrespective of min.
        EchoConverter conv = new EchoConverter();
        FormatInfo fi = new FormatInfo(10, 4, false, false); // min =10, max =4
        conv.setFormattingInfo(fi);

        StringBuilder sb = new StringBuilder();
        conv.write(sb, "abcdefghij"); // length 10 > max 4
        // leftTruncate false → keep first 4 chars
        assertEquals("abcd", sb.toString());
    }

    // ------------------------------------------------------------------------
    // 4.  Additional sanity checks (hashCode/equals of FormatInfo are not part
    //    of FormattingConverter but are exercised indirectly)
    // ------------------------------------------------------------------------

    @Test
    public void testFormattingInfoEqualityDoesNotAffectWrite() {
        EchoConverter conv = new EchoConverter();
        FormatInfo fi1 = new FormatInfo(3, 5);
        FormatInfo fi2 = new FormatInfo(3, 5);
        assertEquals(fi1, fi2); // sanity check for FormatInfo equality

        conv.setFormattingInfo(fi1);
        StringBuilder sb = new StringBuilder();
        conv.write(sb, "ab");
        // min =3 → right pad to length 3
        assertEquals("ab ", sb.toString());
    }
}
