package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_getMax_4_STest {

    @Test
    public void testGetMax() {
        // Verify the default max value (should be Integer.MAX_VALUE)
        FormatInfo defaultInfo = new FormatInfo();
        assertEquals("Default max should be Integer.MAX_VALUE", Integer.MAX_VALUE, defaultInfo.getMax());

        // Set a custom max value and verify it is returned correctly
        int customMax = 42;
        FormatInfo customInfo = new FormatInfo();
        customInfo.setMax(customMax);
        assertEquals("Custom max should be returned by getMax()", customMax, customInfo.getMax());
    }
}
