package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_toBoolean_15_SBDTest {

    @Test
    public void testToBoolean() {
        // default value true
        assertTrue(OptionHelper.toBoolean("true", false));
        assertTrue(OptionHelper.toBoolean("TRUE", false));
        assertTrue(OptionHelper.toBoolean("  true  ", false));

        // default value false
        assertFalse(OptionHelper.toBoolean("false", true));
        assertFalse(OptionHelper.toBoolean("FALSE", true));
        assertFalse(OptionHelper.toBoolean("\tfalse\n", true));

        // null value should return the supplied default
        assertTrue(OptionHelper.toBoolean(null, true));
        assertFalse(OptionHelper.toBoolean(null, false));

        // unrecognised strings should return the supplied default
        assertTrue(OptionHelper.toBoolean("yes", true));
        assertFalse(OptionHelper.toBoolean("yes", false));
        assertTrue(OptionHelper.toBoolean("nope", true));
        assertFalse(OptionHelper.toBoolean("nope", false));
        assertTrue(OptionHelper.toBoolean("  something  ", true));
        assertFalse(OptionHelper.toBoolean("  something  ", false));
    }
}
