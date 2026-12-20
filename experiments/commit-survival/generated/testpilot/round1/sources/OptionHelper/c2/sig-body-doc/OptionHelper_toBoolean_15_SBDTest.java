package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_toBoolean_15_SBDTest {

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

        // any other string should yield the default supplied
        assertTrue(OptionHelper.toBoolean("yes", true));
        assertFalse(OptionHelper.toBoolean("yes", false));
        assertTrue(OptionHelper.toBoolean("nope", true));
        assertFalse(OptionHelper.toBoolean("nope", false));
        assertTrue(OptionHelper.toBoolean("123", true));
        assertFalse(OptionHelper.toBoolean("123", false));
    }
}
