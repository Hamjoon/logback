package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_getMin_6_SBTest {

    @Test
    public void testGetMin() {
        // Typical positive minimum
        FormatInfo fiPositive = new FormatInfo(5, 10);
        assertEquals("Positive min should be returned", 5, fiPositive.getMin());

        // Zero as minimum
        FormatInfo fiZero = new FormatInfo(0, 0);
        assertEquals("Zero min should be returned", 0, fiZero.getMin());

        // Negative minimum (allowed by the constructor, should be returned unchanged)
        FormatInfo fiNegative = new FormatInfo(-3, 2);
        assertEquals("Negative min should be returned", -3, fiNegative.getMin());
    }
}
