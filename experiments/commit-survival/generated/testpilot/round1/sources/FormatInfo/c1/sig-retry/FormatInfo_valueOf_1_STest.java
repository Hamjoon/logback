package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_valueOf_1_STest {

    @Test
    public void testValueOf() {
        // simple minimum width
        FormatInfo fi1 = FormatInfo.valueOf("5");
        assertEquals(5, fi1.getMin());
        assertEquals(Integer.MAX_VALUE, fi1.getMax());
        assertFalse(fi1.isLeftAligned());

        // left‑aligned minimum width
        FormatInfo fi2 = FormatInfo.valueOf("-5");
        assertEquals(5, fi2.getMin());
        assertEquals(Integer.MAX_VALUE, fi2.getMax());
        assertTrue(fi2.isLeftAligned());

        // minimum and maximum width
        FormatInfo fi3 = FormatInfo.valueOf("5.10");
        assertEquals(5, fi3.getMin());
        assertEquals(10, fi3.getMax());
        assertFalse(fi3.isLeftAligned());

        // left‑aligned with minimum and maximum width
        FormatInfo fi4 = FormatInfo.valueOf("-5.10");
        assertEquals(5, fi4.getMin());
        assertEquals(10, fi4.getMax());
        assertTrue(fi4.isLeftAligned());

        // invalid format should raise IllegalArgumentException
        try {
            FormatInfo.valueOf("abc");
            fail("Expected IllegalArgumentException for input \"abc\"");
        } catch (IllegalArgumentException e) {
            // expected exception
        }
    }
}
