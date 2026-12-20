package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isEmpty_16_SBDTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue(OptionHelper.isEmpty(null));

        // empty string should be considered empty
        assertTrue(OptionHelper.isEmpty(""));

        // a string containing only a space is considered empty by OptionHelper
        assertTrue(OptionHelper.isEmpty(" "));

        // a non‑empty string should not be considered empty
        assertFalse(OptionHelper.isEmpty("test"));

        // other whitespace‑only characters (e.g., newline) are also considered empty
        assertTrue(OptionHelper.isEmpty("\n"));
    }
}
