package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNotEmtpy_20_SBTest {

    @Test
    public void testIsNotEmtpy() {
        // null array should be considered empty → isNotEmtpy returns false
        assertFalse(OptionHelper.isNotEmtpy(null));

        // empty array should be considered empty → isNotEmtpy returns false
        assertFalse(OptionHelper.isNotEmtpy(new Object[0]));

        // array with a non‑null element should be considered not empty → true
        assertTrue(OptionHelper.isNotEmtpy(new Object[] { "value" }));

        // array with a null element but non‑zero length should also be considered not empty → true
        assertTrue(OptionHelper.isNotEmtpy(new Object[] { null }));

        // array with multiple elements (including nulls) should be considered not empty → true
        assertTrue(OptionHelper.isNotEmtpy(new Object[] { null, "another" }));
    }
}
