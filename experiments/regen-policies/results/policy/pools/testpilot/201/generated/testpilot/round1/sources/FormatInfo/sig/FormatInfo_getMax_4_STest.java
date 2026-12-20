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

        // Verify that a custom max set via constructor is returned correctly
        int customMax = 42;
        FormatInfo customInfo = new FormatInfo(0, customMax);
        assertEquals("Custom max should be returned as set", customMax, customInfo.getMax());

        // Verify that setting max via setter updates the value
        FormatInfo setterInfo = new FormatInfo();
        setterInfo.setMax(customMax);
        assertEquals("Max after setter should be updated", customMax, setterInfo.getMax());
    }
}
