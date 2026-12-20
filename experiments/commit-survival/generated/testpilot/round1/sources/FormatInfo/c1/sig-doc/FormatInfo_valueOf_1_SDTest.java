package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_valueOf_1_SDTest {

    @Test
    public void testValueOf() {
        // Simple minimum width
        FormatInfo fi1 = FormatInfo.valueOf("5");
        assertEquals(5, fi1.getMin());
        assertEquals(Integer.MAX_VALUE, fi1.getMax());
        assertTrue(fi1.isLeftPad());
        assertFalse(fi1.isLeftAlign());

        // Only maximum width
        FormatInfo fi2 = FormatInfo.valueOf(".7");
        assertEquals(0, fi2.getMin());
        assertEquals(7, fi2.getMax());
        assertTrue(fi2.isLeftPad());
        assertFalse(fi2.isLeftAlign());

        // Both minimum and maximum width
        FormatInfo fi3 = FormatInfo.valueOf("5.7");
        assertEquals(5, fi3.getMin());
        assertEquals(7, fi3.getMax());
        assertTrue(fi3.isLeftPad());
        assertFalse(fi3.isLeftAlign());

        // Left‑aligned (negative minimum)
        FormatInfo fi4 = FormatInfo.valueOf("-5.7");
        assertEquals(5, fi4.getMin());
        assertEquals(7, fi4.getMax());
        assertTrue(fi4.isLeftPad());
        assertTrue(fi4.isLeftAlign());

        // Invalid input should raise an exception
        try {
            FormatInfo.valueOf("invalid");
            fail("Expected IllegalArgumentException for malformed input");
        } catch (IllegalArgumentException e) {
            // Expected path
        }
    }
}
