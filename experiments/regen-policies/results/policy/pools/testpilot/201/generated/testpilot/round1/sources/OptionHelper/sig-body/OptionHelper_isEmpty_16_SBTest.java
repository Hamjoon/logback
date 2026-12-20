package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isEmpty_16_SBTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue(OptionHelper.isEmpty(null));

        // empty string should be considered empty
        assertTrue(OptionHelper.isEmpty(""));

        // strings that contain only whitespace characters should be considered empty
        assertTrue(OptionHelper.isEmpty("   "));
        assertTrue(OptionHelper.isEmpty("\t\n\r"));
        assertTrue(OptionHelper.isEmpty(" \t \n "));

        // strings that contain any non‑whitespace character should NOT be considered empty
        assertFalse(OptionHelper.isEmpty("a"));
        assertFalse(OptionHelper.isEmpty(" a "));
        assertFalse(OptionHelper.isEmpty("null"));
        assertFalse(OptionHelper.isEmpty("0"));
        assertFalse(OptionHelper.isEmpty("false"));
    }
}
