package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;

public class FormatInfo_toString_12_SBTest {

    @Test
    public void testToString() {
        // Test a non‑default configuration
        FormatInfo custom = new FormatInfo(5, 10, true, true);
        String expectedCustom = "FormatInfo(5, 10, true, true)";
        assertEquals(expectedCustom, custom.toString());

        // Test the default configuration (no‑arg constructor)
        FormatInfo defaults = new FormatInfo();
        String expectedDefaults = "FormatInfo(0, 2147483647, false, false)";
        assertEquals(expectedDefaults, defaults.toString());
    }
}
