package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNullOrEmpty_17_SDTest {

    @Test
    public void testIsNullOrEmpty() {
        // Null input should be considered null or empty
        assertTrue("null should be considered null or empty", OptionHelper.isNullOrEmpty((String) null));

        // Empty string should be considered null or empty
        assertTrue("empty string should be considered null or empty", OptionHelper.isNullOrEmpty(""));

        // A string containing only whitespace is NOT empty according to the contract
        assertFalse("whitespace string should NOT be considered null or empty", OptionHelper.isNullOrEmpty(" "));

        // A regular non‑empty string should not be considered null or empty
        assertFalse("non‑empty string should NOT be considered null or empty", OptionHelper.isNullOrEmpty("test"));
    }
}
