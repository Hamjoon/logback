package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_getMin_6_SBTest {

    @Test
    public void testGetMin() {
        // Verify the default minimum value (as defined by FormatInfo)
        FormatInfo defaultInfo = new FormatInfo();
        assertEquals("Default min should be Integer.MIN_VALUE",
                Integer.MIN_VALUE, defaultInfo.getMin());

        // Verify a custom minimum value set via the constructor
        int expectedMin = 7;
        int max = 15; // arbitrary max value
        FormatInfo customInfo = new FormatInfo(expectedMin, max);
        assertEquals("Custom min should match the value passed to the constructor",
                expectedMin, customInfo.getMin());
    }
}
