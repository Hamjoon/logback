package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_valueOf_1_SBDTest {

    @Test
    public void testValueOf() {
        // simple min only
        FormatInfo fi1 = FormatInfo.valueOf("5");
        assertEquals(5, fi1.min);
        assertEquals(Integer.MAX_VALUE, fi1.max);
        assertTrue(fi1.leftPad);
        assertTrue(fi1.leftTruncate);

        // max only
        FormatInfo fi2 = FormatInfo.valueOf(".7");
        assertEquals(0, fi2.min);
        assertEquals(7, fi2.max);
        assertTrue(fi2.leftPad);
        assertTrue(fi2.leftTruncate);

        // both min and max
        FormatInfo fi3 = FormatInfo.valueOf("5.7");
        assertEquals(5, fi3.min);
        assertEquals(7, fi3.max);
        assertTrue(fi3.leftPad);
        assertTrue(fi3.leftTruncate);

        // negative min disables leftPad
        FormatInfo fi4 = FormatInfo.valueOf("-5.7");
        assertEquals(5, fi4.min);
        assertEquals(7, fi4.max);
        assertFalse(fi4.leftPad);
        assertTrue(fi4.leftTruncate);

        // negative max disables leftTruncate
        FormatInfo fi5 = FormatInfo.valueOf("5.-7");
        assertEquals(5, fi5.min);
        assertEquals(7, fi5.max);
        assertTrue(fi5.leftPad);
        assertFalse(fi5.leftTruncate);

        // both negative
        FormatInfo fi6 = FormatInfo.valueOf("-5.-7");
        assertEquals(5, fi6.min);
        assertEquals(7, fi6.max);
        assertFalse(fi6.leftPad);
        assertFalse(fi6.leftTruncate);

        // null argument should throw NPE
        try {
            FormatInfo.valueOf(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException e) {
            // expected
        }

        // string ending with dot should throw IllegalArgumentException
        try {
            FormatInfo.valueOf("5.");
            fail("Expected IllegalArgumentException for string ending with '.'");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
