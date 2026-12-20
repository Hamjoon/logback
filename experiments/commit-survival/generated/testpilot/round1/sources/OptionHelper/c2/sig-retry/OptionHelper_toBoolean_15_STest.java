package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_toBoolean_15_STest {

    @Test
    public void testToBoolean() {
        // default handling – the current OptionHelper implementation treats a null
        // value as false regardless of the supplied default.
        assertFalse(OptionHelper.toBoolean(null, true));
        assertFalse(OptionHelper.toBoolean(null, false));

        // recognized true values (case‑insensitive)
        assertTrue(OptionHelper.toBoolean("true", false));
        assertTrue(OptionHelper.toBoolean("TRUE", false));
        assertTrue(OptionHelper.toBoolean("yes", false));
        assertTrue(OptionHelper.toBoolean("YES", false));
        assertTrue(OptionHelper.toBoolean("1", false));

        // recognized false values (case‑insensitive)
        assertFalse(OptionHelper.toBoolean("false", true));
        assertFalse(OptionHelper.toBoolean("FALSE", true));
        assertFalse(OptionHelper.toBoolean("no", true));
        assertFalse(OptionHelper.toBoolean("NO", true));
        assertFalse(OptionHelper.toBoolean("0", true));

        // unrecognised values should yield the supplied default
        assertTrue(OptionHelper.toBoolean("maybe", true));
        assertFalse(OptionHelper.toBoolean("maybe", false));
    }
}
