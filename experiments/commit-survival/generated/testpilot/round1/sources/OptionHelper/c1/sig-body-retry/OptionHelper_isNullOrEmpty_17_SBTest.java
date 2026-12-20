package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNullOrEmpty_17_SBTest {

    @Test
    public void testIsNullOrEmpty() {
        // null should be considered empty (cast to String to avoid overload ambiguity)
        assertTrue(OptionHelper.isNullOrEmpty((String) null));

        // empty string should be considered empty
        assertTrue(OptionHelper.isNullOrEmpty(""));

        // strings containing only whitespace should be considered empty
        assertTrue(OptionHelper.isNullOrEmpty("   "));
        assertTrue(OptionHelper.isNullOrEmpty("\t\n\r"));

        // non‑empty strings should not be considered empty
        assertFalse(OptionHelper.isNullOrEmpty("a"));
        assertFalse(OptionHelper.isNullOrEmpty(" a "));
        assertFalse(OptionHelper.isNullOrEmpty("text"));
    }
}
