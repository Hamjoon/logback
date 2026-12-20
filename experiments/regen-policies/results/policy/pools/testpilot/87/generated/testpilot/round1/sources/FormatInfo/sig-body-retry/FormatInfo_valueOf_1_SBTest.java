package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_valueOf_1_SBTest {

    @Test
    public void testValueOf() {
        // 1. Normal case with both min and max positive
        FormatInfo fi1 = FormatInfo.valueOf("10.5");
        assertEquals(10, fi1.getMin());
        assertEquals(5, fi1.getMax());
        assertTrue(fi1.isLeftPad());
        assertTrue(fi1.isLeftTruncate());

        // 2. Negative min (leftPad should become false, min stored as positive)
        FormatInfo fi2 = FormatInfo.valueOf("-8.3");
        assertEquals(8, fi2.getMin());
        assertEquals(3, fi2.getMax());
        assertFalse(fi2.isLeftPad());
        assertTrue(fi2.isLeftTruncate());

        // 3. Negative max (leftTruncate should become false, max stored as positive)
        FormatInfo fi3 = FormatInfo.valueOf("7.-4");
        assertEquals(7, fi3.getMin());
        assertEquals(4, fi3.getMax());
        assertTrue(fi3.isLeftPad());
        assertFalse(fi3.isLeftTruncate());

        // 4. Only min supplied
        FormatInfo fi4 = FormatInfo.valueOf("12");
        assertEquals(12, fi4.getMin());
        // max should stay at its default (Integer.MAX_VALUE in Logback)
        assertEquals(Integer.MAX_VALUE, fi4.getMax());
        assertTrue(fi4.isLeftPad());
        assertTrue(fi4.isLeftTruncate());

        // 5. Only max supplied (leading dot)
        FormatInfo fi5 = FormatInfo.valueOf(".6");
        // min stays default (0)
        assertEquals(0, fi5.getMin());
        assertEquals(6, fi5.getMax());
        assertTrue(fi5.isLeftPad());
        assertTrue(fi5.isLeftTruncate());

        // 6. Empty string – all defaults
        FormatInfo fi6 = FormatInfo.valueOf("");
        assertEquals(0, fi6.getMin());
        assertEquals(Integer.MAX_VALUE, fi6.getMax());
        assertTrue(fi6.isLeftPad());
        assertTrue(fi6.isLeftTruncate());

        // 7. String ending with a dot should throw IllegalArgumentException
        try {
            FormatInfo.valueOf("5.");
            fail("Expected IllegalArgumentException for string ending with '.'");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // 8. Null argument should throw NullPointerException
        try {
            FormatInfo.valueOf(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException e) {
            // expected
        }
    }
}
