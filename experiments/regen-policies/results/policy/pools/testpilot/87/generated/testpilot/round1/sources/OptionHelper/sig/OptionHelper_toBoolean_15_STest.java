package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_toBoolean_15_STest {

    @Test
    public void testToBoolean() {
        // true values
        assertTrue(OptionHelper.toBoolean("true", false));
        assertTrue(OptionHelper.toBoolean("TrUe", false));
        assertTrue(OptionHelper.toBoolean("  true  ", false));

        // false values
        assertFalse(OptionHelper.toBoolean("false", true));
        assertFalse(OptionHelper.toBoolean("FaLsE", true));
        assertFalse(OptionHelper.toBoolean("  false  ", true));

        // null value should return the supplied default
        assertTrue(OptionHelper.toBoolean(null, true));
        assertFalse(OptionHelper.toBoolean(null, false));

        // unrecognised strings should also return the supplied default
        assertTrue(OptionHelper.toBoolean("notABoolean", true));
        assertFalse(OptionHelper.toBoolean("notABoolean", false));
    }
}
