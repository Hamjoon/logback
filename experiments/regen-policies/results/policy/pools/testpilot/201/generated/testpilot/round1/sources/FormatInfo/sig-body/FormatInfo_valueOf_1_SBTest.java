package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class FormatInfo_valueOf_1_SBTest {

    @Test
    public void testValueOf() {
        // normal case: both min and max positive
        FormatInfo fi1 = FormatInfo.valueOf("10.5");
        assertEquals(10, fi1.min);
        assertEquals(5, fi1.max);
        assertTrue(fi1.leftPad);
        assertTrue(fi1.leftTruncate);

        // negative min disables left padding
        FormatInfo fi2 = FormatInfo.valueOf("-8.3");
        assertEquals(8, fi2.min);
        assertEquals(3, fi2.max);
        assertFalse(fi2.leftPad);
        assertTrue(fi2.leftTruncate);

        // negative max disables left truncation
        FormatInfo fi3 = FormatInfo.valueOf("7.-2");
        assertEquals(7, fi3.min);
        assertEquals(2, fi3.max);
        assertTrue(fi3.leftPad);
        assertFalse(fi3.leftTruncate);

        // only min part, max should stay at default (Integer.MAX_VALUE)
        FormatInfo fi4 = FormatInfo.valueOf("12");
        assertEquals(12, fi4.min);
        assertEquals(Integer.MAX_VALUE, fi4.max);
        assertTrue(fi4.leftPad);
        assertTrue(fi4.leftTruncate);

        // null argument -> NullPointerException
        try {
            FormatInfo.valueOf(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException e) {
            // expected
        }

        // string ending with '.' -> IllegalArgumentException
        try {
            FormatInfo.valueOf("5.");
            fail("Expected IllegalArgumentException for string ending with '.'");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
