package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_toBoolean_15_SDTest {

    @Test
    public void testToBoolean() {
        // true values (case‑insensitive, with surrounding whitespace)
        assertTrue(OptionHelper.toBoolean("true", false));
        assertTrue(OptionHelper.toBoolean("TRUE", false));
        assertTrue(OptionHelper.toBoolean("  true  ", false));

        // false values (case‑insensitive, with surrounding whitespace)
        assertFalse(OptionHelper.toBoolean("false", true));
        assertFalse(OptionHelper.toBoolean("FALSE", true));
        assertFalse(OptionHelper.toBoolean("\tfalse\n", true));

        // null should return the supplied default
        assertTrue(OptionHelper.toBoolean(null, true));
        assertFalse(OptionHelper.toBoolean(null, false));

        // unrecognised strings should return the supplied default
        assertTrue(OptionHelper.toBoolean("yes", true));
        assertFalse(OptionHelper.toBoolean("yes", false));
        assertTrue(OptionHelper.toBoolean("", true));
        assertFalse(OptionHelper.toBoolean("", false));
        assertTrue(OptionHelper.toBoolean("  ", true));
        assertFalse(OptionHelper.toBoolean("  ", false));
    }
}
