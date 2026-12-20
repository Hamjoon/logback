package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_valueOf_1_SBDTest {

    @Test
    public void testValueOf() {
        // Normal positive values
        FormatInfo fiPos = FormatInfo.valueOf("5.7");
        assertEquals("min should be 5", 5, fiPos.getMin());
        assertEquals("max should be 7", 7, fiPos.getMax());
        assertTrue("leftPad should be true for positive min", fiPos.isLeftPad());
        assertTrue("leftTruncate should be true for positive max", fiPos.isLeftTruncate());

        // Negative min disables left padding
        FormatInfo fiNegMin = FormatInfo.valueOf("-5.7");
        assertEquals("min should be 5 (absolute value)", 5, fiNegMin.getMin());
        assertFalse("leftPad should be false for negative min", fiNegMin.isLeftPad());
        assertEquals("max should remain 7", 7, fiNegMin.getMax());
        assertTrue("leftTruncate should stay true when max is positive", fiNegMin.isLeftTruncate());

        // Negative max disables left truncation
        FormatInfo fiNegMax = FormatInfo.valueOf("5.-7");
        assertEquals("min should be 5", 5, fiNegMax.getMin());
        assertEquals("max should be 7 (absolute value)", 7, fiNegMax.getMax());
        assertTrue("leftPad should stay true when min is positive", fiNegMax.isLeftPad());
        assertFalse("leftTruncate should be false for negative max", fiNegMax.isLeftTruncate());

        // Null argument should throw NullPointerException
        try {
            FormatInfo.valueOf(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException expected) {
            // expected
        }

        // String ending with a dot should throw IllegalArgumentException
        try {
            FormatInfo.valueOf("5.");
            fail("Expected IllegalArgumentException for string ending with '.'");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
