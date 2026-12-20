package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_getMin_6_STest {

    @Test
    public void testGetMin() {
        // Verify the default minimum value (as defined by FormatInfo's no‑arg constructor)
        FormatInfo defaultInfo = new FormatInfo();
        assertEquals("Default min should be Integer.MIN_VALUE", Integer.MIN_VALUE, defaultInfo.getMin());

        // Verify that a custom minimum value is returned correctly
        int expectedMin = 7;
        int expectedMax = 15; // max is irrelevant for this test
        FormatInfo customInfo = new FormatInfo(expectedMin, expectedMax);
        assertEquals("Custom min should be returned", expectedMin, customInfo.getMin());
    }
}
