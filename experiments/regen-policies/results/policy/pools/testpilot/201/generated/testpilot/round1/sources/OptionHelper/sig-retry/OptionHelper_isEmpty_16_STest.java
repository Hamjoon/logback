package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isEmpty_16_STest {

    @Test
    public void testIsEmpty() {
        // null should be considered empty
        assertTrue(OptionHelper.isEmpty(null));

        // empty string should be considered empty
        assertTrue(OptionHelper.isEmpty(""));

        // a string containing only whitespace is considered empty by the current implementation
        assertTrue(OptionHelper.isEmpty(" "));
        assertTrue(OptionHelper.isEmpty("\t"));
        assertTrue(OptionHelper.isEmpty("\n"));

        // a non‑empty string should not be considered empty
        assertFalse(OptionHelper.isEmpty("test"));
        assertFalse(OptionHelper.isEmpty("null"));
        assertFalse(OptionHelper.isEmpty("  a  "));
    }
}
