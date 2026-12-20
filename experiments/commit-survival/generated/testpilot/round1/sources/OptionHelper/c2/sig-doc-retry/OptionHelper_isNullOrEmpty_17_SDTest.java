package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNullOrEmpty_17_SDTest {

    @Test
    public void testIsNullOrEmpty() {
        // null should be considered empty – cast to String to avoid overload ambiguity
        assertTrue("null should be treated as empty", OptionHelper.isNullOrEmpty((String) null));

        // empty string should be considered empty
        assertTrue("empty string should be treated as empty", OptionHelper.isNullOrEmpty(""));

        // a string containing only whitespace is NOT empty
        assertFalse("whitespace string should NOT be treated as empty", OptionHelper.isNullOrEmpty(" "));

        // a regular non‑empty string should not be considered empty
        assertFalse("non‑empty string should NOT be treated as empty", OptionHelper.isNullOrEmpty("logback"));
    }
}
