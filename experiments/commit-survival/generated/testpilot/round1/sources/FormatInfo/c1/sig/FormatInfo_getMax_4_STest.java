package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_getMax_4_STest {

    @Test
    public void testGetMax() {
        // 1. Verify the default max value (should be Integer.MAX_VALUE)
        FormatInfo defaultInfo = new FormatInfo();
        assertEquals("Default max should be Integer.MAX_VALUE", Integer.MAX_VALUE, defaultInfo.getMax());

        // 2. Set a custom max value and verify it is returned correctly
        FormatInfo customInfo = new FormatInfo();
        int customMax = 42;
        customInfo.setMax(customMax);
        assertEquals("Custom max should be returned", customMax, customInfo.getMax());

        // 3. Verify that a negative max (e.g., -1) is also returned as‑is
        FormatInfo negativeInfo = new FormatInfo();
        int negativeMax = -1;
        negativeInfo.setMax(negativeMax);
        assertEquals("Negative max should be returned unchanged", negativeMax, negativeInfo.getMax());
    }
}
