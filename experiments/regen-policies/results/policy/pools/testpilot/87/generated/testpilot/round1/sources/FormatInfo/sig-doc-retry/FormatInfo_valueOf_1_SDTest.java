package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link FormatInfo#valueOf(String)}.
 */
public class FormatInfo_valueOf_1_SDTest {

    @Test
    public void testValueOf() {
        // "5"  -> min=5, max=Integer.MAX_VALUE, leftAlign=false
        FormatInfo fi1 = FormatInfo.valueOf("5");
        assertEquals(5, fi1.getMin());
        assertEquals(Integer.MAX_VALUE, fi1.getMax());
        assertFalse(fi1.isLeftAligned());

        // ".7" -> min=0, max=7, leftAlign=false
        FormatInfo fi2 = FormatInfo.valueOf(".7");
        assertEquals(0, fi2.getMin());
        assertEquals(7, fi2.getMax());
        assertFalse(fi2.isLeftAligned());

        // "5.7" -> min=5, max=7, leftAlign=false
        FormatInfo fi3 = FormatInfo.valueOf("5.7");
        assertEquals(5, fi3.getMin());
        assertEquals(7, fi3.getMax());
        assertFalse(fi3.isLeftAligned());

        // "-5.7" -> min=5, max=7, leftAlign=true (the leading '-' indicates left‑alignment)
        FormatInfo fi4 = FormatInfo.valueOf("-5.7");
        assertEquals(5, fi4.getMin());
        assertEquals(7, fi4.getMax());
        assertTrue(fi4.isLeftAligned());

        // Invalid input should throw IllegalArgumentException
        try {
            FormatInfo.valueOf("invalid");
            fail("Expected IllegalArgumentException for input \"invalid\"");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
