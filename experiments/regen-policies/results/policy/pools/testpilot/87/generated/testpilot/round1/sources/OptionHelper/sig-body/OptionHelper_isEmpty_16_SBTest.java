package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isEmpty_16_SBTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue(OptionHelper.isEmpty(null));

        // empty string
        assertTrue(OptionHelper.isEmpty(""));

        // strings that contain only whitespace characters
        assertTrue(OptionHelper.isEmpty("   "));
        assertTrue(OptionHelper.isEmpty("\t\n "));

        // non‑empty strings must return false
        assertFalse(OptionHelper.isEmpty("a"));
        assertFalse(OptionHelper.isEmpty(" false "));
        assertFalse(OptionHelper.isEmpty("0"));
    }
}
