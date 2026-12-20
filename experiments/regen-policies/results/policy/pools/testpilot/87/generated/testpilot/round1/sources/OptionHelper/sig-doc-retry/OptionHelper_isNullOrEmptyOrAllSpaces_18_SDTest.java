package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNullOrEmptyOrAllSpaces_18_SDTest {

    @Test
    public void testIsNullOrEmptyOrAllSpaces() {
        // Null input should be considered null/empty/all‑spaces
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(null));

        // Empty string should be considered null/empty/all‑spaces
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(""));

        // String consisting only of spaces should be considered null/empty/all‑spaces
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("   "));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(" \t ")); // tabs are also whitespace

        // Strings containing any non‑space character must return false
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("a"));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces(" a"));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("a "));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces(" a "));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("test"));

        // Newline (and other whitespace characters) are treated as “space” by the method,
        // so they should return true.
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("\n"));
    }
}
