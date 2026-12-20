package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNullOrEmpty_17_STest {

    @Test
    public void testIsNullOrEmpty() {
        // null should be considered null or empty – cast to String to avoid overload ambiguity
        assertTrue("null should be null or empty", OptionHelper.isNullOrEmpty((String) null));

        // empty string should be considered null or empty
        assertTrue("empty string should be null or empty", OptionHelper.isNullOrEmpty(""));

        // non‑empty string should not be considered null or empty
        assertFalse("non‑empty string should not be null or empty", OptionHelper.isNullOrEmpty("a"));

        // string containing only whitespace is not empty according to the method contract
        assertFalse("whitespace string should not be null or empty", OptionHelper.isNullOrEmpty(" "));
    }
}
