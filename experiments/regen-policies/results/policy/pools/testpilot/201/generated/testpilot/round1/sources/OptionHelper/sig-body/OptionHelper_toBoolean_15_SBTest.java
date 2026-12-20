package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_toBoolean_15_SBTest {

    @Test
    public void testToBoolean() {
        // default value true, input null -> should return default (true)
        assertTrue(OptionHelper.toBoolean(null, true));

        // default value false, input null -> should return default (false)
        assertFalse(OptionHelper.toBoolean(null, false));

        // Various true representations (case‑insensitive, with surrounding whitespace)
        assertTrue(OptionHelper.toBoolean("true", false));
        assertTrue(OptionHelper.toBoolean("TRUE", false));
        assertTrue(OptionHelper.toBoolean("  true  ", false));
        assertTrue(OptionHelper.toBoolean("\tTrUe\n", false));

        // Various false representations (case‑insensitive, with surrounding whitespace)
        assertFalse(OptionHelper.toBoolean("false", true));
        assertFalse(OptionHelper.toBoolean("FALSE", true));
        assertFalse(OptionHelper.toBoolean("  false  ", true));
        assertFalse(OptionHelper.toBoolean("\nFaLsE\r", true));

        // Unrecognised strings should yield the supplied default
        assertTrue(OptionHelper.toBoolean("yes", true));
        assertFalse(OptionHelper.toBoolean("yes", false));
        assertTrue(OptionHelper.toBoolean("nope", true));
        assertFalse(OptionHelper.toBoolean("nope", false));
        assertTrue(OptionHelper.toBoolean("123", true));
        assertFalse(OptionHelper.toBoolean("123", false));
    }
}
