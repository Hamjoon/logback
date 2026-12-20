package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNullOrEmptyOrAllSpaces_18_STest {

    @Test
    public void testIsNullOrEmptyOrAllSpaces() {
        // null should be considered null/empty/all‑spaces
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(null));

        // empty string should be considered null/empty/all‑spaces
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(""));

        // strings that contain only space characters should be considered null/empty/all‑spaces
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(" "));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("   "));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("\t"));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("\n"));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces("\r\n"));
        assertTrue(OptionHelper.isNullOrEmptyOrAllSpaces(" \t \n "));

        // strings that contain any non‑space character should NOT be considered null/empty/all‑spaces
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("a"));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces(" a"));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("a "));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces(" a "));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("foo"));
        assertFalse(OptionHelper.isNullOrEmptyOrAllSpaces("  foo  "));
    }
}
