package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_toBoolean_15_STest {

    @Test
    public void testToBoolean() {
        // default handling when value is null
        assertTrue("null should return default true", OptionHelper.toBoolean(null, true));
        assertFalse("null should return default false", OptionHelper.toBoolean(null, false));

        // recognised true values (case‑insensitive, trimmed)
        assertTrue("lower‑case true", OptionHelper.toBoolean("true", false));
        assertTrue("upper‑case TRUE", OptionHelper.toBoolean("TRUE", false));
        assertTrue("trimmed true", OptionHelper.toBoolean("  true  ", false));

        // recognised false values (case‑insensitive, trimmed)
        assertFalse("lower‑case false", OptionHelper.toBoolean("false", true));
        assertFalse("upper‑case FALSE", OptionHelper.toBoolean("FALSE", true));
        assertFalse("trimmed false", OptionHelper.toBoolean("  false  ", true));

        // unrecognised values should fall back to the supplied default
        assertTrue("unknown value with default true", OptionHelper.toBoolean("maybe", true));
        assertFalse("unknown value with default false", OptionHelper.toBoolean("maybe", false));
    }
}
