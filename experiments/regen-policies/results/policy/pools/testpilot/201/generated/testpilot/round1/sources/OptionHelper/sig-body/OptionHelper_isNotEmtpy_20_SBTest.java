package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNotEmtpy_20_SBTest {

    @Test
    public void testIsNotEmtpy() {
        // null array should be considered empty → isNotEmtpy returns false
        assertFalse("null array should return false", OptionHelper.isNotEmtpy(null));

        // empty array should be considered empty → isNotEmtpy returns false
        assertFalse("empty array should return false", OptionHelper.isNotEmtpy(new Object[0]));

        // non‑empty array should return true
        Object[] nonEmpty = new Object[] { "element" };
        assertTrue("non‑empty array should return true", OptionHelper.isNotEmtpy(nonEmpty));

        // another non‑empty case with multiple elements
        Object[] many = new Object[] { 1, 2, 3 };
        assertTrue("array with multiple elements should return true", OptionHelper.isNotEmtpy(many));
    }
}
