package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isEmpty_16_SBDTest {

    @Test
    public void testIsEmpty() {
        // Null should be considered empty
        assertTrue("null should be empty", OptionHelper.isEmpty(null));

        // Empty string should be considered empty
        assertTrue("empty string should be empty", OptionHelper.isEmpty(""));

        // Strings containing only whitespace characters should be considered empty
        assertTrue("spaces only should be empty", OptionHelper.isEmpty("   "));
        assertTrue("tabs and newlines only should be empty", OptionHelper.isEmpty("\t\n\r"));

        // Non‑empty strings should not be considered empty
        assertFalse("non‑empty string should not be empty", OptionHelper.isEmpty("a"));
        assertFalse("string with leading space but content should not be empty", OptionHelper.isEmpty(" a"));
        assertFalse("regular word should not be empty", OptionHelper.isEmpty("test"));
    }
}
