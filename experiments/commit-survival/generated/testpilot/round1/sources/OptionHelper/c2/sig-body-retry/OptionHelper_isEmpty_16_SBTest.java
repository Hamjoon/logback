package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isEmpty_16_SBTest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue("null should be empty", OptionHelper.isEmpty(null));

        // empty string should be considered empty
        assertTrue("empty string should be empty", OptionHelper.isEmpty(""));

        // a string containing only whitespace is considered empty by OptionHelper
        assertTrue("whitespace string should be empty", OptionHelper.isEmpty("   "));

        // a non‑empty string should not be considered empty
        assertFalse("non‑empty string should not be empty", OptionHelper.isEmpty("logback"));
    }
}
