package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_valueOf_1_SBTest {

    @Test
    public void testValueOf() {
        // 1. normal positive min and max
        FormatInfo fi1 = FormatInfo.valueOf("5.10");
        assertEquals(5, fi1.getMin());
        assertEquals(10, fi1.getMax());
        assertTrue(fi1.isLeftPad());
        assertTrue(fi1.isLeftTruncate());

        // 2. negative min (leftPad should become false)
        FormatInfo fi2 = FormatInfo.valueOf("-3.8");
        assertEquals(3, fi2.getMin());
        assertEquals(8, fi2.getMax());
        assertFalse(fi2.isLeftPad());
        assertTrue(fi2.isLeftTruncate());

        // 3. negative max (leftTruncate should become false)
        FormatInfo fi3 = FormatInfo.valueOf("4.-6");
        assertEquals(4, fi3.getMin());
        assertEquals(6, fi3.getMax());
        assertTrue(fi3.isLeftPad());
        assertFalse(fi3.isLeftTruncate());

        // 4. both min and max negative
        FormatInfo fi4 = FormatInfo.valueOf("-2.-5");
        assertEquals(2, fi4.getMin());
        assertEquals(5, fi4.getMax());
        assertFalse(fi4.isLeftPad());
        assertFalse(fi4.isLeftTruncate());

        // 5. only min part (no dot)
        FormatInfo fi5 = FormatInfo.valueOf("7");
        assertEquals(7, fi5.getMin());
        // max defaults to Integer.MAX_VALUE in the original implementation
        assertEquals(Integer.MAX_VALUE, fi5.getMax());
        assertTrue(fi5.isLeftPad());
        assertTrue(fi5.isLeftTruncate());

        // 6. null argument should throw NullPointerException
        try {
            FormatInfo.valueOf(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException e) {
            // expected
        }

        // 7. string ending with '.' should throw IllegalArgumentException
        try {
            FormatInfo.valueOf("3.");
            fail("Expected IllegalArgumentException for string ending with '.'");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
