package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_valueOf_1_SBTest {

    @Test
    public void testValueOf() {
        // normal positive min and max
        FormatInfo fi1 = FormatInfo.valueOf("10.5");
        assertEquals(10, fi1.getMin());
        assertEquals(5, fi1.getMax());
        assertTrue(fi1.isLeftPad());
        assertTrue(fi1.isLeftTruncate());

        // negative min disables leftPad
        FormatInfo fi2 = FormatInfo.valueOf("-8.3");
        assertEquals(8, fi2.getMin());
        assertFalse(fi2.isLeftPad());
        assertEquals(3, fi2.getMax());
        assertTrue(fi2.isLeftTruncate());

        // negative max disables leftTruncate
        FormatInfo fi3 = FormatInfo.valueOf("7.-4");
        assertEquals(7, fi3.getMin());
        assertEquals(4, fi3.getMax());
        assertTrue(fi3.isLeftPad());
        assertFalse(fi3.isLeftTruncate());

        // only min part
        FormatInfo fi4 = FormatInfo.valueOf("12");
        assertEquals(12, fi4.getMin());
        assertEquals(Integer.MAX_VALUE, fi4.getMax());
        assertTrue(fi4.isLeftPad());
        assertTrue(fi4.isLeftTruncate());

        // only max part (empty min)
        FormatInfo fi5 = FormatInfo.valueOf(".9");
        assertEquals(0, fi5.getMin());
        assertEquals(9, fi5.getMax());
        assertTrue(fi5.isLeftPad());
        assertTrue(fi5.isLeftTruncate());

        // empty string yields defaults
        FormatInfo fi6 = FormatInfo.valueOf("");
        assertEquals(0, fi6.getMin());
        assertEquals(Integer.MAX_VALUE, fi6.getMax());
        assertTrue(fi6.isLeftPad());
        assertTrue(fi6.isLeftTruncate());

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
