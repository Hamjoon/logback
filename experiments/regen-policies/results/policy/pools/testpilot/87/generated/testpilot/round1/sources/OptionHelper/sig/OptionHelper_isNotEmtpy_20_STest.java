package ch.qos.logback.core.util;

import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class OptionHelper_isNotEmtpy_20_STest {

    @Test
    public void testIsNotEmtpy() {
        // null array should be considered empty → isNotEmtpy returns false
        Object[] nullArray = null;
        assertFalse("null array should return false", OptionHelper.isNotEmtpy(nullArray));

        // empty array should be considered empty → isNotEmtpy returns false
        Object[] emptyArray = new Object[0];
        assertFalse("empty array should return false", OptionHelper.isNotEmtpy(emptyArray));

        // array with a non‑null element should be considered not empty → true
        Object[] singleElement = new Object[] { "value" };
        assertTrue("array with one element should return true", OptionHelper.isNotEmtpy(singleElement));

        // array with multiple elements (including nulls) should still be not empty → true
        Object[] mixedArray = new Object[] { null, "foo", null };
        assertTrue("array with multiple elements (including nulls) should return true", OptionHelper.isNotEmtpy(mixedArray));
    }
}
