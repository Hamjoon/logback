package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_toBoolean_15_SBTest {

    @Test
    public void testToBoolean() {
        // null value should return the supplied default
        assertTrue(OptionHelper.toBoolean(null, true));
        assertFalse(OptionHelper.toBoolean(null, false));

        // recognised true values (case‑insensitive, trimmed)
        assertTrue(OptionHelper.toBoolean("true", false));
        assertTrue(OptionHelper.toBoolean("TRUE", false));
        assertTrue(OptionHelper.toBoolean("  true  ", false));
        assertTrue(OptionHelper.toBoolean("\tTrUe\n", false));

        // recognised false values (case‑insensitive, trimmed)
        assertFalse(OptionHelper.toBoolean("false", true));
        assertFalse(OptionHelper.toBoolean("FALSE", true));
        assertFalse(OptionHelper.toBoolean("  false  ", true));
        assertFalse(OptionHelper.toBoolean("\nFaLsE\r", true));

        // unrecognised values should fall back to the default
        assertTrue(OptionHelper.toBoolean("yes", false));
        assertFalse(OptionHelper.toBoolean("no", true));
        assertTrue(OptionHelper.toBoolean("123", false));
        assertFalse(OptionHelper.toBoolean("abc", true));
    }
}
