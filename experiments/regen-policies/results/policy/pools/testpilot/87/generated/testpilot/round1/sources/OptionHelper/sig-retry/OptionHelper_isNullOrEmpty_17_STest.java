package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNullOrEmpty_17_STest {

    @Test
    public void testIsNullOrEmpty() {
        // null should be considered null or empty
        assertTrue("null should be null or empty", OptionHelper.isNullOrEmpty((String) null));

        // empty string should be considered null or empty
        assertTrue("empty string should be null or empty", OptionHelper.isNullOrEmpty(""));

        // a string containing only whitespace is NOT empty according to the method contract
        assertFalse("whitespace string should NOT be null or empty", OptionHelper.isNullOrEmpty(" "));

        // a regular non‑empty string should not be considered null or empty
        assertFalse("non‑empty string should NOT be null or empty", OptionHelper.isNullOrEmpty("logback"));
    }
}
