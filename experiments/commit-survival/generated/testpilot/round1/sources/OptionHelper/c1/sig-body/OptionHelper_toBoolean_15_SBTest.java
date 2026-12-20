package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_toBoolean_15_SBTest {

    @Test
    public void testToBoolean() {
        // null value should return the supplied default
        assertTrue(OptionHelper.toBoolean(null, true));
        assertFalse(OptionHelper.toBoolean(null, false));

        // Recognised true values (case‑insensitive, trimmed)
        assertTrue(OptionHelper.toBoolean("true", false));
        assertTrue(OptionHelper.toBoolean("TRUE", false));
        assertTrue(OptionHelper.toBoolean("  true  ", false));
        assertTrue(OptionHelper.toBoolean("\tTrUe\n", false));

        // Recognised false values (case‑insensitive, trimmed)
        assertFalse(OptionHelper.toBoolean("false", true));
        assertFalse(OptionHelper.toBoolean("FALSE", true));
        assertFalse(OptionHelper.toBoolean("  false  ", true));
        assertFalse(OptionHelper.toBoolean("\nFaLsE\r", true));

        // Unrecognised values should fall back to the default
        assertTrue(OptionHelper.toBoolean("yes", true));
        assertFalse(OptionHelper.toBoolean("yes", false));
        assertTrue(OptionHelper.toBoolean("no", true));
        assertFalse(OptionHelper.toBoolean("no", false));
        assertTrue(OptionHelper.toBoolean("randomString", true));
        assertFalse(OptionHelper.toBoolean("randomString", false));
    }
}
