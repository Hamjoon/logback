package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_getMin_6_STest {

    @Test
    public void testGetMin() {
        // Verify the default minimum value
        FormatInfo defaultInfo = new FormatInfo();
        assertEquals("Default min should be 0", 0, defaultInfo.getMin());

        // Verify that a custom minimum value is returned correctly
        int expectedMin = 7;
        int expectedMax = 15; // max is irrelevant for this test
        FormatInfo customInfo = new FormatInfo(expectedMin, expectedMax);
        assertEquals("Custom min should be returned", expectedMin, customInfo.getMin());
    }
}
