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

        // Strings that contain only space characters (including tabs and newlines) should be true
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("   "));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("\t"));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("\n"));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(" \t \n "));

        // Strings that contain any non‑space character should be false
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("a"));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces(" a"));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("a "));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces(" a b "));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("0"));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("null"));
    }
}
