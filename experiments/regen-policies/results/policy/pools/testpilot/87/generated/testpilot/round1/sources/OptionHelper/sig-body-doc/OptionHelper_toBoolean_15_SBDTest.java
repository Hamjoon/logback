package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_toBoolean_15_SBDTest {

    @Test
    public void testToBoolean() {
        // default value true
        assertTrue("null should return default true", OptionHelper.toBoolean(null, true));
        // default value false
        assertFalse("null should return default false", OptionHelper.toBoolean(null, false));

        // exact true/false (case‑insensitive)
        assertTrue(OptionHelper.toBoolean("true", false));
        assertTrue(OptionHelper.toBoolean("TRUE", false));
        assertTrue(OptionHelper.toBoolean("TrUe", false));
        assertFalse(OptionHelper.toBoolean("false", true));
        assertFalse(OptionHelper.toBoolean("FALSE", true));
        assertFalse(OptionHelper.toBoolean("FaLsE", true));

        // leading/trailing whitespace is ignored
        assertTrue(OptionHelper.toBoolean("  true  ", false));
        assertFalse(OptionHelper.toBoolean("\tfalse\n", true));

        // any other string returns the supplied default
        assertTrue(OptionHelper.toBoolean("yes", true));
        assertFalse(OptionHelper.toBoolean("yes", false));
        assertTrue(OptionHelper.toBoolean("nope", true));
        assertFalse(OptionHelper.toBoolean("nope", false));
        assertTrue(OptionHelper.toBoolean("123", true));
        assertFalse(OptionHelper.toBoolean("123", false));
    }
}
