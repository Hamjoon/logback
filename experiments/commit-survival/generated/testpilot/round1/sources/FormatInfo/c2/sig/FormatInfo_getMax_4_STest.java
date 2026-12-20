package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_getMax_4_STest {

    @Test
    public void testGetMax() {
        // Create a FormatInfo with explicit min and max values
        int expectedMin = 3;
        int expectedMax = 12;
        FormatInfo formatInfo = new FormatInfo(expectedMin, expectedMax);

        // Verify that getMax returns the max value supplied to the constructor
        assertEquals("The max value should match the value provided to the constructor",
                     expectedMax, formatInfo.getMax());

        // Also verify that getMin returns the expected min (sanity check)
        assertEquals("The min value should match the value provided to the constructor",
                     expectedMin, formatInfo.getMin());
    }
}
