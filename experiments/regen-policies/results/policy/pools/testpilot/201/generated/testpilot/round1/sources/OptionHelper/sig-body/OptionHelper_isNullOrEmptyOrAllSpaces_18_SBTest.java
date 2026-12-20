package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNullOrEmptyOrAllSpaces_18_SBTest {

    @Test
    public void testIsNullOrEmptyOrAllSpaces() {
        // Null input should be considered null/empty/all‑spaces
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(null));

        // Empty string
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(""));

        // Strings that contain only whitespace characters
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("   "));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("\t"));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("\n"));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(" \t \n "));

        // Strings that contain non‑whitespace characters should return false
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("a"));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces(" abc "));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("0"));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("null")); // literal "null" is not null
    }
}
