package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNullOrEmpty_17_SBTest {

    @Test
    public void testIsNullOrEmpty() {
        // Null input should be considered null or empty
        assertTrue(OptionHelper.isNullOrEmpty((String) null));

        // Empty string should be considered null or empty
        assertTrue(OptionHelper.isNullOrEmpty(""));

        // Strings containing only whitespace characters should be considered null or empty
        assertTrue(OptionHelper.isNullOrEmpty("   "));
        assertTrue(OptionHelper.isNullOrEmpty("\t\n\r"));

        // Non‑empty strings (even if they contain surrounding whitespace) should NOT be considered null or empty
        assertFalse(OptionHelper.isNullOrEmpty("a"));
        assertFalse(OptionHelper.isNullOrEmpty(" a "));
        assertFalse(OptionHelper.isNullOrEmpty("text"));
    }
}
