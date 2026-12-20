package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNullOrEmpty_17_SDTest {

    @Test
    public void testIsNullOrEmpty() {
        // null should be considered null or empty
        assertTrue(OptionHelper.isNullOrEmpty((String) null));

        // empty string should be considered null or empty
        assertTrue(OptionHelper.isNullOrEmpty(""));

        // a string containing only whitespace is NOT empty
        assertFalse(OptionHelper.isNullOrEmpty(" "));

        // a non‑empty string should return false
        assertFalse(OptionHelper.isNullOrEmpty("logback"));
    }
}
