package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_valueOf_1_SBTest {

    @Test
    public void testValueOf() {
        // normal positive min and max
        FormatInfo fi1 = FormatInfo.valueOf("10.5");
        assertEquals(10, fi1.min);
        assertEquals(5, fi1.max);
        assertTrue(fi1.leftPad);
        assertTrue(fi1.leftTruncate);

        // negative min disables leftPad
        FormatInfo fi2 = FormatInfo.valueOf("-8.3");
        assertEquals(8, fi2.min);
        assertFalse(fi2.leftPad);
        assertEquals(3, fi2.max);
        assertTrue(fi2.leftTruncate);

        // negative max disables leftTruncate
        FormatInfo fi3 = FormatInfo.valueOf("7.-4");
        assertEquals(7, fi3.min);
        assertEquals(4, fi3.max);
        assertTrue(fi3.leftPad);
        assertFalse(fi3.leftTruncate);

        // only min part
        FormatInfo fi4 = FormatInfo.valueOf("12");
        assertEquals(12, fi4.min);
        assertEquals(Integer.MAX_VALUE, fi4.max);
        assertTrue(fi4.leftPad);
        assertTrue(fi4.leftTruncate);

        // only max part (empty min)
        FormatInfo fi5 = FormatInfo.valueOf(".9");
        assertEquals(0, fi5.min);
        assertEquals(9, fi5.max);
        assertTrue(fi5.leftPad);
        assertTrue(fi5.leftTruncate);

        // empty string yields defaults
        FormatInfo fi6 = FormatInfo.valueOf("");
        assertEquals(0, fi6.min);
        assertEquals(Integer.MAX_VALUE, fi6.max);
        assertTrue(fi6.leftPad);
        assertTrue(fi6.leftTruncate);

        // null argument should throw NullPointerException
        try {
            FormatInfo.valueOf(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException ignored) {
            // expected
        }

        // trailing dot should throw IllegalArgumentException
        try {
            FormatInfo.valueOf("5.");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException ignored) {
            // expected
        }
    }
}
