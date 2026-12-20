package ch.qos.logback.core.util;

import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNotEmtpy_19_SBTest {

    @Test
    public void testIsNotEmtpy() {
        // null array should be considered empty → isNotEmtpy returns false
        Object[] nullArray = null;
        assertFalse("null array should return false", OptionHelper.isNotEmtpy(nullArray));

        // empty array should be considered empty → isNotEmtpy returns false
        Object[] emptyArray = new Object[0];
        assertFalse("empty array should return false", OptionHelper.isNotEmtpy(emptyArray));

        // non‑empty array (even if it contains null elements) should return true
        Object[] nonEmptyArray = new Object[] { null, "test", 123 };
        assertTrue("non‑empty array should return true", OptionHelper.isNotEmtpy(nonEmptyArray));
    }
}
