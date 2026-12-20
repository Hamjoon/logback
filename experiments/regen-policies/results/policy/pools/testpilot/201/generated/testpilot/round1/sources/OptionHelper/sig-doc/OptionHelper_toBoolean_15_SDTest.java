package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_toBoolean_15_SDTest {

    @Test
    public void testToBoolean() {
        // values that should be interpreted as true (case‑insensitive)
        assertTrue(OptionHelper.toBoolean("true", false));
        assertTrue(OptionHelper.toBoolean("TRUE", false));
        assertTrue(OptionHelper.toBoolean("TrUe", false));

        // values that should be interpreted as false (case‑insensitive)
        assertFalse(OptionHelper.toBoolean("false", true));
        assertFalse(OptionHelper.toBoolean("FALSE", true));
        assertFalse(OptionHelper.toBoolean("FaLsE", true));

        // values that are not "true" or "false" must return the supplied default
        assertTrue(OptionHelper.toBoolean("yes", true));
        assertFalse(OptionHelper.toBoolean("yes", false));
        assertTrue(OptionHelper.toBoolean("no", true));
        assertFalse(OptionHelper.toBoolean("no", false));

        // null input must also return the supplied default
        assertTrue(OptionHelper.toBoolean(null, true));
        assertFalse(OptionHelper.toBoolean(null, false));
    }
}
