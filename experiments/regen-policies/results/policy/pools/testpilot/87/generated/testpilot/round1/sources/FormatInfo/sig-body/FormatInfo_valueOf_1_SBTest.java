package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_valueOf_1_SBTest {

    @Test
    public void testValueOf() {
        // 1. Normal case with both min and max positive
        FormatInfo fi1 = FormatInfo.valueOf("10.5");
        assertEquals(10, fi1.min);
        assertEquals(5, fi1.max);
        assertTrue(fi1.leftPad);
        assertTrue(fi1.leftTruncate);

        // 2. Negative min (leftPad should become false, min stored as positive)
        FormatInfo fi2 = FormatInfo.valueOf("-8.3");
        assertEquals(8, fi2.min);
        assertEquals(3, fi2.max);
        assertFalse(fi2.leftPad);
        assertTrue(fi2.leftTruncate);

        // 3. Negative max (leftTruncate should become false, max stored as positive)
        FormatInfo fi3 = FormatInfo.valueOf("7.-4");
        assertEquals(7, fi3.min);
        assertEquals(4, fi3.max);
        assertTrue(fi3.leftPad);
        assertFalse(fi3.leftTruncate);

        // 4. Only min supplied
        FormatInfo fi4 = FormatInfo.valueOf("12");
        assertEquals(12, fi4.min);
        // max should stay at its default (Integer.MAX_VALUE in Logback)
        assertEquals(Integer.MAX_VALUE, fi4.max);
        assertTrue(fi4.leftPad);
        assertTrue(fi4.leftTruncate);

        // 5. Only max supplied (leading dot)
        FormatInfo fi5 = FormatInfo.valueOf(".6");
        // min stays default (0)
        assertEquals(0, fi5.min);
        assertEquals(6, fi5.max);
        assertTrue(fi5.leftPad);
        assertTrue(fi5.leftTruncate);

        // 6. Empty string – all defaults
        FormatInfo fi6 = FormatInfo.valueOf("");
        assertEquals(0, fi6.min);
        assertEquals(Integer.MAX_VALUE, fi6.max);
        assertTrue(fi6.leftPad);
        assertTrue(fi6.leftTruncate);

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
