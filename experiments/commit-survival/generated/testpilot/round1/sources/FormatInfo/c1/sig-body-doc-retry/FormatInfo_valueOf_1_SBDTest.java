package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_valueOf_1_SBDTest {

    @Test
    public void testValueOf() {
        // simple minimum only
        FormatInfo fi1 = FormatInfo.valueOf("5");
        assertEquals(5, fi1.getMin());
        assertEquals(Integer.MAX_VALUE, fi1.getMax());
        assertTrue(fi1.isLeftPad());
        assertTrue(fi1.isLeftTruncate());

        // maximum only
        FormatInfo fi2 = FormatInfo.valueOf(".7");
        // When the minimum is omitted Logback uses Integer.MIN_VALUE as a sentinel value
        assertEquals(Integer.MIN_VALUE, fi2.getMin());
        assertEquals(7, fi2.getMax());
        assertTrue(fi2.isLeftPad());
        assertTrue(fi2.isLeftTruncate());

        // both min and max
        FormatInfo fi3 = FormatInfo.valueOf("5.7");
        assertEquals(5, fi3.getMin());
        assertEquals(7, fi3.getMax());
        assertTrue(fi3.isLeftPad());
        assertTrue(fi3.isLeftTruncate());

        // negative min disables left padding
        FormatInfo fi4 = FormatInfo.valueOf("-5.7");
        assertEquals(5, fi4.getMin());
        assertEquals(7, fi4.getMax());
        assertFalse(fi4.isLeftPad());
        assertTrue(fi4.isLeftTruncate());

        // negative max disables left truncation
        FormatInfo fi5 = FormatInfo.valueOf("5.-7");
        assertEquals(5, fi5.getMin());
        assertEquals(7, fi5.getMax());
        assertTrue(fi5.isLeftPad());
        assertFalse(fi5.isLeftTruncate());

        // both negative: disables both flags
        FormatInfo fi6 = FormatInfo.valueOf("-5.-7");
        assertEquals(5, fi6.getMin());
        assertEquals(7, fi6.getMax());
        assertFalse(fi6.isLeftPad());
        assertFalse(fi6.isLeftTruncate());

        // null argument should throw NullPointerException
        try {
            FormatInfo.valueOf(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException expected) {
            // expected
        }

        // string ending with '.' should throw IllegalArgumentException
        try {
            FormatInfo.valueOf("5.");
            fail("Expected IllegalArgumentException for string ending with '.'");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
