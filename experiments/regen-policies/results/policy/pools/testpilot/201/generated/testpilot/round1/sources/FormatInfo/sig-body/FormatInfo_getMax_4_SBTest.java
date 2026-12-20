package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_getMax_4_SBTest {

    @Test
    public void testGetMax() {
        // Create a FormatInfo with a known max value
        FormatInfo formatInfo = new FormatInfo(0, 10, false);
        // Verify that getMax returns the value supplied to the constructor
        assertEquals("Initial max should be 10", 10, formatInfo.getMax());

        // Change the max value using the setter
        formatInfo.setMax(20);
        // Verify that getMax reflects the updated value
        assertEquals("Updated max should be 20", 20, formatInfo.getMax());
    }
}
