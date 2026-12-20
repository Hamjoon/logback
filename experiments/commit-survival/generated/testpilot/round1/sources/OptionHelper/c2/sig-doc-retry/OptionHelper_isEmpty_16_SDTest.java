package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isEmpty_16_SDTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue("null should be empty", OptionHelper.isEmpty(null));

        // empty string should be considered empty
        assertTrue("empty string should be empty", OptionHelper.isEmpty(""));

        // non‑empty strings should not be considered empty
        assertFalse("non‑empty string should not be empty", OptionHelper.isEmpty("a"));
        // a string that contains only whitespace is considered empty by OptionHelper
        assertTrue("whitespace-only string should be empty", OptionHelper.isEmpty(" "));
        assertFalse("longer non‑empty string should not be empty", OptionHelper.isEmpty("logback"));
    }
}
