package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_setMax_5_SBTest {

    @Test
    public void testSetMax() {
        // Create a FormatInfo instance with default values
        FormatInfo formatInfo = new FormatInfo();

        // Set a positive max value and verify it is stored correctly
        formatInfo.setMax(10);
        assertEquals("Max should be set to 10", 10, formatInfo.getMax());

        // Set another positive max value and verify
        formatInfo.setMax(0);
        assertEquals("Max should be set to 0", 0, formatInfo.getMax());

        // Set a negative max value (logback uses -1 to indicate 'no maximum')
        formatInfo.setMax(-1);
        assertEquals("Max should be set to -1 (no maximum)", -1, formatInfo.getMax());
    }
}
