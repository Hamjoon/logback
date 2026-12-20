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

        // strings that contain only spaces should be considered empty
        assertTrue(OptionHelper.isEmpty(" "));
        assertTrue(OptionHelper.isEmpty("   "));

        // strings that contain non‑space characters should NOT be considered empty
        assertFalse(OptionHelper.isEmpty("a"));
        assertFalse(OptionHelper.isEmpty(" a "));
        assertFalse(OptionHelper.isEmpty("text"));
    }
}
