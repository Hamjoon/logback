package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_valueOf_1_SBDTest {

    @Test
    public void testValueOf() {
        // simple minimum
        FormatInfo fi1 = FormatInfo.valueOf("5");
        assertEquals(5, fi1.min);
        assertTrue(fi1.leftPad);
        assertEquals(Integer.MAX_VALUE, fi1.max);
        assertTrue(fi1.leftTruncate);

        // only maximum
        FormatInfo fi2 = FormatInfo.valueOf(".7");
        assertEquals(0, fi2.min);
        assertEquals(7, fi2.max);
        assertTrue(fi2.leftTruncate);

        // both min and max
        FormatInfo fi3 = FormatInfo.valueOf("5.7");
        assertEquals(5, fi3.min);
        assertEquals(7, fi3.max);
        assertTrue(fi3.leftPad);
        assertTrue(fi3.leftTruncate);

        // negative min (disable left padding)
        FormatInfo fi4 = FormatInfo.valueOf("-5.7");
        assertEquals(5, fi4.min);
        assertFalse(fi4.leftPad);
        assertEquals(7, fi4.max);
        assertTrue(fi4.leftTruncate);

        // negative max (disable left truncation)
        FormatInfo fi5 = FormatInfo.valueOf("5.-7");
        assertEquals(5, fi5.min);
        assertEquals(7, fi5.max);
        assertTrue(fi5.leftPad);
        assertFalse(fi5.leftTruncate);

        // both min and max negative
        FormatInfo fi6 = FormatInfo.valueOf("-5.-7");
        assertEquals(5, fi6.min);
        assertFalse(fi6.leftPad);
        assertEquals(7, fi6.max);
        assertFalse(fi6.leftTruncate);

        // null argument should throw NullPointerException
        try {
            FormatInfo.valueOf(null);
            fail("Expected NullPointerException");
        } catch (NullPointerException expected) {
            // expected
        }

        // string ending with '.' should throw IllegalArgumentException
        try {
            FormatInfo.valueOf("5.");
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
