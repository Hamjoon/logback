package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_valueOf_1_SBTest {

    @Test
    public void testValueOf() {
        // 1. normal positive min and max
        FormatInfo fi1 = FormatInfo.valueOf("5.10");
        assertEquals(5, fi1.min);
        assertEquals(10, fi1.max);
        assertTrue(fi1.leftPad);
        assertTrue(fi1.leftTruncate);

        // 2. negative min (leftPad should become false)
        FormatInfo fi2 = FormatInfo.valueOf("-3.8");
        assertEquals(3, fi2.min);
        assertEquals(8, fi2.max);
        assertFalse(fi2.leftPad);
        assertTrue(fi2.leftTruncate);

        // 3. negative max (leftTruncate should become false)
        FormatInfo fi3 = FormatInfo.valueOf("4.-6");
        assertEquals(4, fi3.min);
        assertEquals(6, fi3.max);
        assertTrue(fi3.leftPad);
        assertFalse(fi3.leftTruncate);

        // 4. both min and max negative
        FormatInfo fi4 = FormatInfo.valueOf("-2.-5");
        assertEquals(2, fi4.min);
        assertEquals(5, fi4.max);
        assertFalse(fi4.leftPad);
        assertFalse(fi4.leftTruncate);

        // 5. only min part (no dot)
        FormatInfo fi5 = FormatInfo.valueOf("7");
        assertEquals(7, fi5.min);
        // max defaults to Integer.MAX_VALUE in the original implementation
        assertEquals(Integer.MAX_VALUE, fi5.max);
        assertTrue(fi5.leftPad);
        assertTrue(fi5.leftTruncate);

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
