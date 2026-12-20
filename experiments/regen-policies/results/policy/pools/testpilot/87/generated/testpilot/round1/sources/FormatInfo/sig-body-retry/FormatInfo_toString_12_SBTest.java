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
        // The default constructor of FormatInfo initializes the fields to:
        // min = Integer.MIN_VALUE, max = Integer.MAX_VALUE, leftAlign = true, truncation = true
        String expectedDefaults = "FormatInfo(-2147483648, 2147483647, true, true)";
        assertEquals(expectedDefaults, defaults.toString());
    }
}
