package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNullOrEmpty_17_SBDTest {

    @Test
    public void testIsNullOrEmpty() {
        // null input should be considered null or empty
        assertTrue(OptionHelper.isNullOrEmpty((String) null));

        // empty string should be considered null or empty
        assertTrue(OptionHelper.isNullOrEmpty(""));

        // string containing only whitespace should be considered null or empty
        assertTrue(OptionHelper.isNullOrEmpty("   "));
        assertTrue(OptionHelper.isNullOrEmpty("\t\n"));

        // non‑empty strings should not be considered null or empty
        assertFalse(OptionHelper.isNullOrEmpty("a"));
        assertFalse(OptionHelper.isNullOrEmpty("  a  "));
        assertFalse(OptionHelper.isNullOrEmpty("0"));
    }
}
