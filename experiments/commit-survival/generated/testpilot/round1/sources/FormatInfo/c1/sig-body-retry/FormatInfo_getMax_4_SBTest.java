package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_getMax_4_SBTest {

    @Test
    public void testGetMax() {
        // Verify that the max value supplied via the constructor is returned.
        // Use the (int min, int max) constructor which is available.
        FormatInfo custom = new FormatInfo(0, 10);
        assertEquals("Custom max should be 10", 10, custom.getMax());

        // Verify the default constructor yields the expected default max (Integer.MAX_VALUE).
        FormatInfo defaultInfo = new FormatInfo();
        assertEquals("Default max should be Integer.MAX_VALUE",
                Integer.MAX_VALUE, defaultInfo.getMax());
    }
}
