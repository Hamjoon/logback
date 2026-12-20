package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FormatInfo_valueOf_1_SBDTest {

    @Test
    public void testValueOf() {
        // Normal positive values
        FormatInfo fiPos = FormatInfo.valueOf("5.7");
        assertEquals("min should be 5", 5, fiPos.min);
        assertEquals("max should be 7", 7, fiPos.max);
        assertTrue("leftPad should be true for positive min", fiPos.leftPad);
        assertTrue("leftTruncate should be true for positive max", fiPos.leftTruncate);

        // Negative min disables left padding
        FormatInfo fiNegMin = FormatInfo.valueOf("-5.7");
        assertEquals("min should be 5 (absolute value)", 5, fiNegMin.min);
        assertFalse("leftPad should be false for negative min", fiNegMin.leftPad);
        assertEquals("max should remain 7", 7, fiNegMin.max);
        assertTrue("leftTruncate should stay true when max is positive", fiNegMin.leftTruncate);

        // Negative max disables left truncation
        FormatInfo fiNegMax = FormatInfo.valueOf("5.-7");
        assertEquals("min should be 5", 5, fiNegMax.min);
        assertEquals("max should be 7 (absolute value)", 7, fiNegMax.max);
        assertTrue("leftPad should stay true when min is positive", fiNegMax.leftPad);
        assertFalse("leftTruncate should be false for negative max", fiNegMax.leftTruncate);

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
