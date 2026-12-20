package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_valueOf_1_SBTest {

    @Test
    public void testValueOf() {
        // normal case: both min and max positive
        FormatInfo fi1 = FormatInfo.valueOf("10.5");
        assertEquals(10, fi1.getMin());
        assertEquals(5,  fi1.getMax());
        assertTrue(fi1.isLeftPad());
        assertTrue(fi1.isLeftTruncate());

        // negative min disables left padding
        FormatInfo fi2 = FormatInfo.valueOf("-8.3");
        assertEquals(8,  fi2.getMin());
        assertEquals(3,  fi2.getMax());
        assertFalse(fi2.isLeftPad());
        assertTrue(fi2.isLeftTruncate());

        // negative max disables left truncation
        FormatInfo fi3 = FormatInfo.valueOf("7.-2");
        assertEquals(7,  fi3.getMin());
        assertEquals(2,  fi3.getMax());
        assertTrue(fi3.isLeftPad());
        assertFalse(fi3.isLeftTruncate());

        // only min part, max should stay at default (Integer.MAX_VALUE)
        FormatInfo fi4 = FormatInfo.valueOf("12");
        assertEquals(12, fi4.getMin());
        assertEquals(Integer.MAX_VALUE, fi4.getMax());
        assertTrue(fi4.isLeftPad());
        assertTrue(fi4.isLeftTruncate());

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
