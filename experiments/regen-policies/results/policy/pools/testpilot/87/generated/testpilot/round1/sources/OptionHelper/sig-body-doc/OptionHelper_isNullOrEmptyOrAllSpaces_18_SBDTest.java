package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNullOrEmptyOrAllSpaces_18_SBDTest {

    @Test
    public void testIsNullOrEmptyOrAllSpaces() {
        // Null input should be considered null/empty/all‑spaces
        assertTrue("null should be true", OptionHelper.isNullOrEmptyOrAllSpaces(null));

        // Empty string
        assertTrue("empty string should be true", OptionHelper.isNullOrEmptyOrAllSpaces(""));

        // Strings that contain only whitespace characters
        assertTrue("spaces only should be true", OptionHelper.isNullOrEmptyOrAllSpaces("   "));
        assertTrue("tabs only should be true", OptionHelper.isNullOrEmptyOrAllSpaces("\t\t"));
        assertTrue("mixed whitespace should be true", OptionHelper.isNullOrEmptyOrAllSpaces(" \t\n\r "));

        // Strings that contain non‑whitespace characters should be false
        assertFalse("single non‑space character should be false", OptionHelper.isNullOrEmptyOrAllSpaces("a"));
        assertFalse("leading space with character should be false", OptionHelper.isNullOrEmptyOrAllSpaces(" a"));
        assertFalse("trailing space with character should be false", OptionHelper.isNullOrEmptyOrAllSpaces("a "));
        assertFalse("embedded spaces with characters should be false", OptionHelper.isNullOrEmptyOrAllSpaces("a b"));
        assertFalse("unicode non‑space character should be false", OptionHelper.isNullOrEmptyOrAllSpaces("\u00A0a")); // non‑breaking space + a
    }
}
