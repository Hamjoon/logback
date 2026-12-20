package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_equals_10_STest {

    @Test
    public void testEquals() {
        // default instances should be equal
        FormatInfo default1 = new FormatInfo();
        FormatInfo default2 = new FormatInfo();
        assertTrue(default1.equals(default2));
        assertTrue(default2.equals(default1));

        // instances with identical state should be equal
        // the fourth argument (truncate) is set to false to match the default behaviour
        FormatInfo fi1 = new FormatInfo(5, 10, true, false);
        FormatInfo fi2 = new FormatInfo(5, 10, true, false);
        assertTrue(fi1.equals(fi2));
        assertTrue(fi2.equals(fi1));

        // different min value -> not equal
        FormatInfo diffMin = new FormatInfo(6, 10, true, false);
        assertFalse(fi1.equals(diffMin));

        // different max value -> not equal
        FormatInfo diffMax = new FormatInfo(5, 11, true, false);
        assertFalse(fi1.equals(diffMax));

        // different leftPad flag -> not equal
        FormatInfo diffPad = new FormatInfo(5, 10, false, false);
        assertFalse(fi1.equals(diffPad));

        // comparison with null -> not equal
        assertFalse(fi1.equals(null));

        // comparison with an object of a different type -> not equal
        assertFalse(fi1.equals("some string"));
    }
}
