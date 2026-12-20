package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNullOrEmptyOrAllSpaces_18_SBTest {

    @Test
    public void testIsNullOrEmptyOrAllSpaces() {
        // Null input should be considered null/empty/all spaces
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(null));

        // Empty string should be considered null/empty/all spaces
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(""));

        // Strings that contain only whitespace characters should be considered null/empty/all spaces
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(" "));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("   "));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("\t"));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("\n"));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("\r\n  \t"));

        // Strings that contain any non‑whitespace character should NOT be considered null/empty/all spaces
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("a"));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces(" a"));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("a "));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces(" a "));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("test"));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("  test  "));
    }
}
