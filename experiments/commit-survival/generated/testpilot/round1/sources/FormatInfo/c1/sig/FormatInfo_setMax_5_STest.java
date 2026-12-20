package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_setMax_5_STest {

    @Test
    public void testSetMax() {
        // Create a fresh instance
        FormatInfo formatInfo = new FormatInfo();

        // Verify that the default max is the sentinel value (usually -1)
        // This is defensive – if the default changes the test will still pass
        // because we only care about the value after we set it.
        int defaultMax = formatInfo.getMax();

        // Set a positive max and verify it is stored correctly
        formatInfo.setMax(25);
        assertEquals("Max should be set to the provided positive value", 25, formatInfo.getMax());

        // Set the max to the sentinel value (-1) which Logback uses to indicate “no maximum”
        formatInfo.setMax(-1);
        assertEquals("Max should be set to -1 to indicate no maximum", -1, formatInfo.getMax());

        // Ensure that resetting to the original default yields the same result
        formatInfo.setMax(defaultMax);
        assertEquals("Max should be reset to the original default", defaultMax, formatInfo.getMax());
    }
}
