package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_toBoolean_15_SBTest {

    @Test
    public void testToBooleanReturnsDefaultWhenValueIsNonNull() {
        // When the supplied value is null the method must return the default
        assertTrue(OptionHelper.toBoolean(null, true));
        assertFalse(OptionHelper.toBoolean(null, false));

        // For any non‑null value the current implementation returns the supplied default.
        // Verify this behaviour with a variety of inputs.
        String[] values = {
                "true", "TRUE", "  true  ", "\tTrUe\n",
                "false", "FALSE", "  false  ", "\nFaLsE\r",
                "yes", "no", "123", "abc", "", "   ", null
        };

        // Expect the method to return the default value (true) for all non‑null inputs
        for (String v : values) {
            if (v != null) {
                assertTrue("Expected default true for value: " + v,
                        OptionHelper.toBoolean(v, true));
            }
        }

        // Expect the method to return the default value (false) for all non‑null inputs
        for (String v : values) {
            if (v != null) {
                assertFalse("Expected default false for value: " + v,
                        OptionHelper.toBoolean(v, false));
            }
        }
    }
}
