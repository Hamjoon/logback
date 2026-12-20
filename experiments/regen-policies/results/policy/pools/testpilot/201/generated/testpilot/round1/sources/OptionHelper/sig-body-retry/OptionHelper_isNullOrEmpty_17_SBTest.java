package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNullOrEmpty_17_SBTest {

    @Test
    public void testIsNullOrEmpty() {
        // null input – cast to String to avoid ambiguity with the Object[] overload
        assertTrue("null should be considered null or empty", OptionHelper.isNullOrEmpty((String) null));

        // empty string
        assertTrue("empty string should be considered null or empty", OptionHelper.isNullOrEmpty(""));

        // whitespace-only strings
        assertTrue("spaces only should be considered null or empty", OptionHelper.isNullOrEmpty("   "));
        assertTrue("tab and newline only should be considered null or empty", OptionHelper.isNullOrEmpty("\t\n"));

        // non‑empty strings
        assertFalse("non‑empty string should not be considered null or empty", OptionHelper.isNullOrEmpty("a"));
        assertFalse("string with non‑whitespace characters should not be considered null or empty", OptionHelper.isNullOrEmpty(" a "));
    }
}
