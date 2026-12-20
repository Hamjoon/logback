package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_valueOf_1_SDTest {

    @Test
    public void testValueOf() {
        // "5"  -> min=5, max=0, leftAlign=false
        FormatInfo fi1 = FormatInfo.valueOf("5");
        assertEquals(5, fi1.getMin());
        assertEquals(0, fi1.getMax());
        assertFalse(fi1.isLeftAlign());

        // ".7" -> min=0, max=7, leftAlign=false
        FormatInfo fi2 = FormatInfo.valueOf(".7");
        assertEquals(0, fi2.getMin());
        assertEquals(7, fi2.getMax());
        assertFalse(fi2.isLeftAlign());

        // "5.7" -> min=5, max=7, leftAlign=false
        FormatInfo fi3 = FormatInfo.valueOf("5.7");
        assertEquals(5, fi3.getMin());
        assertEquals(7, fi3.getMax());
        assertFalse(fi3.isLeftAlign());

        // "-5.7" -> min=5, max=7, leftAlign=true
        FormatInfo fi4 = FormatInfo.valueOf("-5.7");
        assertEquals(5, fi4.getMin());
        assertEquals(7, fi4.getMax());
        assertTrue(fi4.isLeftAlign());

        // Invalid input should throw IllegalArgumentException
        try {
            FormatInfo.valueOf("invalid");
            fail("Expected IllegalArgumentException for malformed input");
        } catch (IllegalArgumentException e) {
            // expected exception
        }
    }
}
