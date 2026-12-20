package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_toBoolean_15_SDTest {

    @Test
    public void testToBoolean() {
        // true values (case‑insensitive) should return true regardless of default
        assertTrue(OptionHelper.toBoolean("true", false));
        assertTrue(OptionHelper.toBoolean("TRUE", false));
        assertTrue(OptionHelper.toBoolean("TrUe", false));

        // false values (case‑insensitive) should return false regardless of default
        assertFalse(OptionHelper.toBoolean("false", true));
        assertFalse(OptionHelper.toBoolean("FALSE", true));
        assertFalse(OptionHelper.toBoolean("FaLsE", true));

        // any other string should yield the supplied default
        assertTrue(OptionHelper.toBoolean("yes", true));
        assertFalse(OptionHelper.toBoolean("yes", false));
        assertFalse(OptionHelper.toBoolean("no", false));
        assertTrue(OptionHelper.toBoolean("no", true));

        // null should also yield the default
        assertTrue(OptionHelper.toBoolean(null, true));
        assertFalse(OptionHelper.toBoolean(null, false));
    }
}
