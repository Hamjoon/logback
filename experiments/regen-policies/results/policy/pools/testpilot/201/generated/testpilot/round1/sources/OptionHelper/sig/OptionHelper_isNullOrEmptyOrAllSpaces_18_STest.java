package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNullOrEmptyOrAllSpaces_18_STest {

    @Test
    public void testIsNullOrEmptyOrAllSpaces() {
        // null should be considered null/empty/all‑spaces
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(null));

        // empty string should be considered null/empty/all‑spaces
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(""));

        // strings that consist only of whitespace characters should be considered null/empty/all‑spaces
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("   "));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("\t\n  "));

        // any string containing a non‑space character must return false
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("a"));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces(" a "));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("foo"));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("  foo  "));
    }
}
